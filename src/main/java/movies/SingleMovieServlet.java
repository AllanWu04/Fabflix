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

@WebServlet(name = "movies.SingleMovieServlet", urlPatterns = "/movie-list/single-movie")
public class SingleMovieServlet extends HttpServlet {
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
        response.setContentType("application/json");
        String movieId = request.getParameter("id");

        PrintWriter out = response.getWriter();

        try (Connection connection = dataSource.getConnection()) {

            String query = "SELECT m.title, m.year, m.director, r.rating, " +
                    "(" +
                    "SELECT GROUP_CONCAT(CONCAT(lim_g.id, '::', lim_g.`name`) ORDER BY lim_g.`name` ASC SEPARATOR ',,') " +
                    "FROM ( " +
                        "SELECT g.id, g.`name` " +
                        "FROM genres g " +
                        "JOIN genres_in_movies gm ON g.id = gm.genreId " +
                        "WHERE gm.movieId = m.id " +
                        ") AS lim_g " +
                    ") as genres, " +

                    "(" +
                    "SELECT GROUP_CONCAT(CONCAT(s.id, '::', s.name) ORDER BY s.appearances DESC, s.name ASC SEPARATOR ',,') " +
                    "FROM ( " +
                        "SELECT s.id, s.name, COUNT(sm.movieId) AS appearances " +
                        "FROM stars s " +
                        "JOIN stars_in_movies sm ON s.id = sm.starId " +
                        "WHERE s.id IN ( " +
                            "SELECT sm.starId " +
                            "FROM stars_in_movies sm " +
                            "WHERE sm.movieId = m.id " +
                            ") " +
                        "GROUP BY s.id, s.name " +
                        "ORDER BY appearances DESC, s.`name` ASC " +
                        ") AS s " +
                    ") AS stars " +

                    "FROM movies m " +

                    "LEFT JOIN ratings r ON m.id = r.movieID " +
                    "LEFT JOIN genres_in_movies gm ON m.id = gm.movieID " +
                    "LEFT JOIN genres g ON gm.genreID = g.id " +
                    "LEFT JOIN stars_in_movies sm ON m.id = sm.movieId " +
                    "LEFT JOIN stars s ON sm.starID = s.id " +

                    "WHERE m.id = ?" +
                    "GROUP BY m.title, m.year, m.director, r.rating; ";

            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                // parameter for WHERE clause
                preparedStatement.setString(1, movieId);

                // perform the query
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if(resultSet.next()) {
                        String movieTitle = resultSet.getString("m.title");
                        String movieYear = resultSet.getString("m.year");
                        String movieDirector = resultSet.getString("m.director");
                        String movieGenres = resultSet.getString("genres");
                        String movieStars = resultSet.getString("stars");
                        String movieRating = resultSet.getString("r.rating");

                        // Create a JsonObject based on the data we retrieve from resultSet
                        JsonObject jsonObject = new JsonObject();

                        jsonObject.addProperty("movieId", movieId);
                        jsonObject.addProperty("movieTitle", movieTitle);
                        jsonObject.addProperty("movieYear", movieYear);
                        jsonObject.addProperty("movieDirector", movieDirector);
                        jsonObject.addProperty("movieGenres", movieGenres);
                        jsonObject.addProperty("movieStars", movieStars);
                        jsonObject.addProperty("movieRating", movieRating);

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
