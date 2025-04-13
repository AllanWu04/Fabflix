import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet("/movie-list")
public class MovieListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        // server user and pw
        String loginUser = "mytestuser";
        String loginPasswd = "My6$Password";
        String loginUrl = "jdbc:mysql://localhost:3306/moviedb";

        // Set response mime type
        response.setContentType("text/html");

        // Get the PrintWriter for writing response
        PrintWriter out = response.getWriter();

        out.println("<html>");
        out.println("<head><title>Fabflix</title></head>");

        try {
            Class.forName("com.mysql.jdbc.Driver").newInstance();
        }
        catch (Exception e) {
            request.getServletContext().log("Error: ", e);

            out.println("<body>");
            out.println("<p>");
            out.println("Exception in doGet: " + e.getMessage());
            out.println("</p>");
            out.print("</body>");
        }

        try (
                Connection connection = DriverManager.getConnection(loginUrl, loginUser, loginPasswd);
                Statement statement = connection.createStatement()) { // create database connection and statement

            // prepare query for top 20 movies and relating data as well as id data for hyperlink queries
            String query = "SELECT m.id, m.title, m.year, m.director, GROUP_CONCAT(DISTINCT g.name SEPARATOR ', ') AS genres, GROUP_CONCAT(DISTINCT CONCAT(s.id, ':', s.name) SEPARATOR ', ') AS stars, r.rating " +
                    "FROM movies m " +
                    "INNER JOIN ratings r ON m.id = r.movieID " +
                    "LEFT JOIN genres_in_movies gm ON m.id = gm.movieID " +
                    "LEFT JOIN genres g ON gm.genreID = g.id " +
                    "LEFT JOIN stars_in_movies sm ON m.id = sm.movieId " +
                    "LEFT JOIN  stars s ON sm.starID = s.id " +
                    "GROUP BY m.id, m.title, m.year, m.director, r.rating " +
                    "ORDER BY r.rating " +
                    "DESC LIMIT 20";

            // execute query
            ResultSet resultSet = statement.executeQuery(query);

            out.println("<body>");
            out.println("<h1>Top 20 Rated Movies</h1>");

            out.println("<table border>");

            // Add table header row
            out.println("<tr>");

            out.println("<td>Title</td>");
            out.println("<td>Year</td>");
            out.println("<td>Director</td>");
            out.println("<td>Genres</td>");
            out.println("<td>Stars</td>");
            out.println("<td>Rating</td>");

            // Add a row for every movie result
            while (resultSet.next()) {
                // get all movie info
                String movieId = resultSet.getString("m.id");
                String movieTitle = resultSet.getString("m.title");
                String movieYear = resultSet.getString("m.year");
                String movieDirector = resultSet.getString("m.director");
                String movieGenres = resultSet.getString("genres");
                String movieStars = resultSet.getString("stars");
                String movieRating = resultSet.getString("r.rating");

                // if results are NULL
                if (movieGenres == null) movieGenres = "N/A";
                if (movieStars == null) movieStars = "N/A";

                out.println("<tr>");
                out.println("<td><a href='movie-list/movie?id=" + movieId + "'>" + movieTitle + "</a></td>");
                out.println("<td>" + movieYear + "</td>");
                out.println("<td>" + movieDirector + "</td>");
                out.println("<td>" + movieGenres + "</td>");
                out.println("<td>" + movieStars + "</td>");
                out.println("<td>" + movieRating + "</td>");
                out.println("</tr>");
            }

            out.println("</table>");
            out.println("</body>");

            resultSet.close();

        } catch (Exception e) {
            /*
             * After you deploy the WAR file through tomcat manager webpage,
             *   there's no console to see the print messages.
             * Tomcat append all the print messages to the file: tomcat_directory/logs/catalina.out
             *
             * To view the last n lines (for example, 100 lines) of messages you can use:
             *   tail -100 catalina.out
             * This can help you debug your program after deploying it on AWS.
             */
            request.getServletContext().log("Error: ", e);

            out.println("<body>");
            out.println("<p>");
            out.println("Exception in doGet: " + e.getMessage());
            out.println("</p>");
            out.print("</body>");
        }

        out.println("</html>");
        out.close();
    }
}
