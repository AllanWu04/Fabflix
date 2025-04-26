import com.google.gson.JsonArray;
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
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

import java.sql.SQLException;

@WebServlet(name = "MovieListServlet", urlPatterns = "/movie-list")
public class MovieListServlet extends HttpServlet {

    private static String getMoviesQuery(String priority, String title, String rating, int rows, int page) {
        String orderInner = "ORDER BY ";
        String orderOuter = "ORDER BY ";

        if(priority.compareTo("rating") == 0) {
            orderInner += "r.rating " + "DESC" + ", m.title " + "ASC";
            orderOuter += "m.rating " + "DESC" + ", m.title " + "ASC";

            //orderInner += "r.rating " + rating + ", m.title " + title;
            //orderOuter += "m.rating " + rating + ", m.title " + title;
        }

        else if (priority.compareTo("title") == 0) {
            orderInner += "m.title " + title + ", r.rating " + rating;
            orderOuter += "m.title " + title + ", m.rating " + rating;
        }

        String limit = " LIMIT " + rows;
        String offset = " OFFSET "+ ((page - 1) * rows);

        return "SELECT m.id, m.title, m.`year`, m.director, rating, " +
                "(" +
                    "SELECT GROUP_CONCAT(lim_g.`name` SEPARATOR ',,')   " +
                    "FROM (" +
                        "SELECT g.`name`, g.id " +
                        "FROM genres g " +
                        "JOIN genres_in_movies gm ON g.id = gm.genreId " +
                        "WHERE gm.movieId = m.id " +
                        "ORDER BY g.`name` ASC " +
                        "LIMIT 3 " +
                    ") AS lim_g " +
                ") as genres, " +
                "(" +
                    "SELECT GROUP_CONCAT(CONCAT(s.id, '::', s.name) SEPARATOR ',,') " +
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
                        "LIMIT 3 " +
                    ") AS s " +
                ") AS stars " +
                "FROM ( " +
                    "SELECT m.id, m.title, m.year, m.director, IFNULL(r.rating, 0) as rating " +
                    "FROM movies m " +
                    "LEFT JOIN ratings r ON m.id = r.movieId " +
                    orderInner +
                    limit + offset +
                ") AS m " +
                orderOuter + ";";
    }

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

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection connection = dataSource.getConnection();
            Statement Statement = connection.createStatement()) {

            JsonArray jsonArray = new JsonArray();

            // get query and perform the query
            try (ResultSet resultSet = Statement.executeQuery(getMoviesQuery("rating", "ASC", "ASC", 20, 1))) {

                // Iterate through each row of resultSet
                while (resultSet.next()) {
                    String movieId = resultSet.getString("m.id");
                    String movieTitle = resultSet.getString("m.title");
                    String movieYear = resultSet.getString("m.year");
                    String movieDirector = resultSet.getString("m.director");
                    String movieGenres = resultSet.getString("genres");
                    String movieStars = resultSet.getString("stars");
                    String movieRating = resultSet.getString("m.rating");

                    // Create a JsonObject based on the data we retrieve from resultSet
                    JsonObject jsonObject = new JsonObject();

                    jsonObject.addProperty("movieId", movieId);
                    jsonObject.addProperty("movieTitle", movieTitle);
                    jsonObject.addProperty("movieYear", movieYear);
                    jsonObject.addProperty("movieDirector", movieDirector);
                    jsonObject.addProperty("movieGenres", movieGenres);
                    jsonObject.addProperty("movieStars", movieStars);
                    jsonObject.addProperty("movieRating", movieRating);

                    jsonArray.add(jsonObject);
                }

                // Log to localhost log
                request.getServletContext().log("getting " + jsonArray.size() + " results");

                // Write JSON string to output
                out.write(jsonArray.toString());

                // Set response status to 200 (OK)
                response.setStatus(200);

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
