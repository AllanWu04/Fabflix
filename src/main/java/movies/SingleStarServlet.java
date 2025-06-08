package main.java.movies;

import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet(name = "movies.SingleStarServlet", urlPatterns = "/movie-list/single-star")
public class SingleStarServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Response mime type
        String starId = request.getParameter("id");

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection connection = dataSource.getConnection()) {

            // prepare query for single star and hyperlinking movies the star is in
            String query = "SELECT s.name, s.birthYear, " +
                    "(SELECT GROUP_CONCAT(DISTINCT CONCAT(m.id, '::', m.title, '::', m.year, '::', m.director) ORDER BY m.year DESC, m.title ASC SEPARATOR ',,') " +
                    "FROM stars_in_movies sm, movies m " +
                    "WHERE sm.movieId = m.id AND s.id = sm.starId " +
                    ") AS movies " +
                    "FROM stars s " +
                    "WHERE s.id = ?; ";

            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                // parameter for WHERE clause
                preparedStatement.setString(1, starId);

                // perform the query
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if(resultSet.next()) {
                        String starName = resultSet.getString("s.name");
                        String starBirthYear = resultSet.getString("s.birthYear");
                        String starMovies = resultSet.getString("movies");

                        // Create a JsonObject based on the data we retrieve from resultSet
                        JsonObject jsonObject = new JsonObject();

                        jsonObject.addProperty("starName", starName);
                        jsonObject.addProperty("starBirthYear", starBirthYear);
                        jsonObject.addProperty("starMovies", starMovies);

                        // Log to localhost log
                        request.getServletContext().log("getting " + jsonObject.size() + " results");

                        // Write JSON string to output
                        out.write(jsonObject.toString());

                        // Set response status to 200 (OK)
                        response.setStatus(200);
                    }
                    else {
                        JsonObject jsonObject = new JsonObject();
                        jsonObject.addProperty("errorMessage", "Movie not found");
                        out.write(jsonObject.toString());
                        response.setStatus(404);
                    }
                }
                catch (SQLException e) {
                    // Handle SQL errors
                    // Write error message JSON object to output
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("errorMessage", e.getMessage());
                    out.write(jsonObject.toString());

                    // Set response status to 500 (Internal Server Error)
                    response.setStatus(500);
                }

            } catch (SQLException e) {
                // Handle SQL errors
                // Write error message JSON object to output
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("errorMessage", e.getMessage());
                out.write(jsonObject.toString());

                // Set response status to 500 (Internal Server Error)
                response.setStatus(500);
            }

        } catch (Exception e) {
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());

            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        } finally {
            out.close();
        }
    }
}
