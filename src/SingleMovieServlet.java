import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.Arrays;
import java.util.stream.Collectors;

@WebServlet("/movie-list/movie")
public class SingleMovieServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String movieId = request.getParameter("id"); // Get movieId from previous servlet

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

        out.println("<br><a href='" + request.getContextPath() + "/movie-list'>Back to Movie List</a>");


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
                Connection connection = DriverManager.getConnection(loginUrl, loginUser, loginPasswd)) {

            // prepare query for top 20 movies and relating data as well as id data for hyperlink queries
            String query = "SELECT m.title, m.year, m.director, " +
                    "GROUP_CONCAT(DISTINCT g.name SEPARATOR ', ') AS genres, " +
                    "GROUP_CONCAT(DISTINCT CONCAT(s.id, ':', s.name) SEPARATOR ', ') AS stars, " +
                    "r.rating " +

                    "FROM movies m " +

                    "INNER JOIN ratings r ON m.id = r.movieID " +
                    "LEFT JOIN genres_in_movies gm ON m.id = gm.movieID " +
                    "LEFT JOIN genres g ON gm.genreID = g.id " +
                    "LEFT JOIN stars_in_movies sm ON m.id = sm.movieId " +
                    "LEFT JOIN  stars s ON sm.starID = s.id " +

                    "WHERE m.id = ?" +
                    "GROUP BY m.title, m.year, m.director, r.rating";


            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                // parameter for WHERE clause
                preparedStatement.setString(1, movieId);

                // execute query
                ResultSet resultSet = preparedStatement.executeQuery();

                // Process the result set
                if (resultSet.next()) { // if there is a movie result
                    String movieTitle = resultSet.getString("m.title");
                    String movieYear = resultSet.getString("m.year");
                    String movieDirector = resultSet.getString("m.director");
                    String movieGenres = resultSet.getString("genres");
                    String movieStars = resultSet.getString("stars");
                    String movieRating = resultSet.getString("r.rating");

                    // if results are NULL
                    if (movieGenres == null) movieGenres = "";
                    if (movieStars == null) movieStars = "";

                    // title of page
                    out.println("<body>");
                    out.println("<h1>" + movieTitle + " (" + movieYear + ")</h1>");

                    out.println("<table border>");

                    // Add table header row
                    out.println("<tr>");

                    out.println("<td>Director</td>");
                    out.println("<td>Genres</td>");
                    out.println("<td>Stars</td>");
                    out.println("<td>Rating</td>");

                    out.println("<tr>");

                    // add table data
                    out.println("<td>" + movieDirector + "</td>");
                    out.println("<td>" + movieGenres + "</td>");

                    String starLinks = Arrays.stream(movieStars.split(", ")) // split to get all separate stars
                            .map(star -> { // for each star get the id and name
                                int sepIdx = star.indexOf(':'); // find index of separator ':'

                                String starId = star.substring(0, sepIdx); // first token is starId
                                String starName = star.substring(sepIdx + 1); // second token is starName

                                return "<a href='movie-list/star?id=" + starId + "'>" + starName + "</a>"; // hyperlink name with id
                            })
                            .collect(Collectors.joining(", ")); // join into one string separated by ", "
                    out.println("<td>" + starLinks + "</td>");

                    out.println("<td>" + movieRating + "</td>");
                    out.println("</tr>");


                    out.println("</table>");
                    out.println("</body>");

                    resultSet.close();

                } else {
                    out.println("<p>Movie not found!</p>");
                }
            } catch (SQLException e) {
                // Handle SQL errors
                out.println("<p>Error fetching movie: " + e.getMessage() + "</p>");
            }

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
