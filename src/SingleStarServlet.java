import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.Arrays;
import java.util.stream.Collectors;

@WebServlet("/movie-list/star")
public class SingleStarServlet extends HttpServlet{
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String starId = request.getParameter("id"); // Get starId from previous servlet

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

        out.println("<br><a href=" + request.getContextPath() + "/movie-list>Back to Movie List</a>");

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

            // prepare query for single star and hyperlinking movies the star is in
            String query = "SELECT s.name, s.birthYear, "+
                    "GROUP_CONCAT(DISTINCT CONCAT(m.id, ':', m.title) SEPARATOR ', ') AS movies " +

                    "FROM stars s " +

                    "LEFT JOIN stars_in_movies sm ON s.id = sm.starId " +
                    "LEFT JOIN movies m ON m.id = sm.movieId " +

                    "WHERE s.id = ?" +
                    "GROUP BY s.name, s.birthYear";


            try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
                // parameter for WHERE clause
                preparedStatement.setString(1, starId);

                // execute query
                ResultSet resultSet = preparedStatement.executeQuery();

                // Process the result set
                if (resultSet.next()) { // if there is a movie result
                    String starName = resultSet.getString("s.name");
                    String starBirthYear = resultSet.getString("s.birthYear");
                    String movies = resultSet.getString("movies");

                    // if results are NULL
                    if (starBirthYear == null) starBirthYear = "N/A";
                    if (movies == null) movies = "N/A";

                    // title of page
                    out.println("<body>");
                    out.println("<h1>" + starName + " (" + starBirthYear + ")</h1>");

                    out.println("<table border>");

                    // Add table header row
                    out.println("<tr>");

                    out.println("<td>Movie Title</td>");

                    out.println("<tr>");

                    // add table data
                    String movieLinks = Arrays.stream(movies.split(", ")) // split to get all separate movies
                            .map(movie -> { // for each movie get the id and title
                                String[] movieTokens = movie.split(":"); // split movie string into [0] id and [1] title

                                return "<a href=" + request.getContextPath() + "/movie-list/movie?id=" + movieTokens[0] + ">" + movieTokens[1] + "</a>"; // hyperlink title with id
                            })
                            .collect(Collectors.joining(", ")); // join into one string separated by ", "
                    out.println("<td>" + movieLinks + "</td>");

                    out.println("</tr>");


                    out.println("</table>");
                    out.println("</body>");

                    resultSet.close();

                } else {
                    out.println("<p>Star not found!</p>");
                }
            } catch (SQLException e) {
                // Handle SQL errors
                out.println("<p>Error fetching star: " + e.getMessage() + "</p>");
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
