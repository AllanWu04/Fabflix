
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

import java.sql.SQLException;

@WebServlet(name = "MovieListServlet", urlPatterns = "/movie-list")
public class MovieListServlet extends HttpServlet {

    private static String getMoviesQuery(HttpSession session) {
        String where = "";

        if (session.getAttribute("prefix") != null) {
            where += "m.title COLLATE utf8mb4_general_ci LIKE '" + session.getAttribute("prefix") + "%' ";
        }

        else {
            if (session.getAttribute("title") != null) {
                where += "m.title COLLATE utf8mb4_general_ci LIKE '%" + session.getAttribute("title") + "%' ";
            }
        }

        if (session.getAttribute("year") != null) {
            if(! where.isEmpty()) {
                where += "AND ";
            }
            where += "m.year = " + session.getAttribute("year") + " ";
        }

        if (session.getAttribute("director") != null) {
            if(! where.isEmpty()) {
                where += "AND ";
            }
            where += "m.director COLLATE utf8mb4_general_ci LIKE '%" + session.getAttribute("director") + "%' ";
        }
        if(session.getAttribute("star") != null) {
            if(! where.isEmpty()) {
                where += "AND ";
            }
            where += "m.id IN ( " +
                    "SELECT sm.movieId " +
                    "FROM stars_in_movies sm " +
                    "INNER JOIN stars s ON sm.starId = s.id " +
                    "WHERE s.name COLLATE utf8mb4_general_ci LIKE '%" + session.getAttribute("star") +"%') ";
        }

        if (!where.isEmpty()) {
            where = "WHERE " + where;
        }

        String orderInner = "ORDER BY ";
        String orderOuter = "ORDER BY ";

        String sortPriority = ((String) session.getAttribute("sortPriority"));
        String ratingSort = ((String) session.getAttribute("ratingSort"));
        String titleSort = ((String) session.getAttribute("titleSort"));

        if(sortPriority.compareTo("rating") == 0) {
            orderInner += "r.rating " + ratingSort + ", m.title " + titleSort;
            orderOuter += "m.rating " + ratingSort + ", m.title " + titleSort;
        }

        else if (sortPriority.compareTo("title") == 0) {
            orderInner += "m.title " + titleSort + ", r.rating " + ratingSort;
            orderOuter += "m.title " + titleSort + ", m.rating " + ratingSort;
        }


        int numRows = (Integer) (session.getAttribute("numRows"));
        int page = (Integer) session.getAttribute("page");

        String limit = " LIMIT " + numRows;
        String offset = " OFFSET "+ ((page - 1) * numRows);

        if (session.getAttribute("genre") != null) {
            return "SELECT m.id, m.title, m.`year`, m.director, rating, " +
                    "(" +
                    "SELECT GROUP_CONCAT(DISTINCT CONCAT(lim_g.id, '::', lim_g.`name`) SEPARATOR ',,')   " +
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
                    "SELECT GROUP_CONCAT(DISTINCT CONCAT(s.id, '::', s.name) SEPARATOR ',,') " +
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
                    "SELECT m.id, m.title, m.`year`, m.director, IFNULL(r.rating, 0) as rating " +
                    "FROM movies m " +
                    "INNER JOIN genres_in_movies gm ON m.id = gm.movieId " +
                    "LEFT JOIN ratings r ON m.id = r.movieId " +
                    "WHERE gm.genreId = " + session.getAttribute("genre") + " " +
                    orderInner +
                    limit + offset +
                    ") AS m " +
                    orderOuter + ";";
        }

        return "SELECT m.id, m.title, m.`year`, m.director, rating, " +
                "(" +
                "SELECT GROUP_CONCAT(CONCAT(lim_g.id, '::', lim_g.`name`) ORDER BY lim_g.`name` ASC SEPARATOR ',,') " +
                "FROM (" +
                "SELECT g.id, g.`name` " +
                "FROM genres g " +
                "JOIN genres_in_movies gm ON g.id = gm.genreId " +
                "WHERE gm.movieId = m.id " +
                "ORDER BY g.`name` ASC " +
                "LIMIT 3 " +
                ") AS lim_g " +
                ") as genres, " +
                "(" +
                "SELECT GROUP_CONCAT(CONCAT(s.id, '::', s.name) ORDER BY s.appearances DESC, s.`name` ASC SEPARATOR ',,') " +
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
                where +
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

        HttpSession session = request.getSession();
        if (request.getParameter("genre") != null) {
            session.setAttribute("genre", request.getParameter("genre"));

            session.setAttribute("prefix", null);
            session.setAttribute("title", null);
            session.setAttribute("year", null);
            session.setAttribute("director", null);
            session.setAttribute("star", null);
        }
        else if (request.getParameter("prefix") != null) {
            session.setAttribute("prefix", request.getParameter("prefix"));

            session.setAttribute("genre", null);
            session.setAttribute("title", null);
            session.setAttribute("year", null);
            session.setAttribute("director", null);
            session.setAttribute("star", null);
        }

        else {
            if (request.getParameter("title") != null && !request.getParameter("title").isEmpty()) {
                session.setAttribute("title", request.getParameter("title"));
            }

            if (request.getParameter("year") != null && !request.getParameter("year").isEmpty()) {
                session.setAttribute("year", request.getParameter("year"));
            }

            if (request.getParameter("director") != null && !request.getParameter("director").isEmpty()) {
                session.setAttribute("director", request.getParameter("director"));
            }

            if (request.getParameter("star") != null && !request.getParameter("star").isEmpty()) {
                session.setAttribute("star", request.getParameter("star"));
            }

            session.setAttribute("genre", null);
            session.setAttribute("prefix", null);
        }

        if (session.getAttribute("ratingSort") == null) {
            session.setAttribute("ratingSort", "DESC");
        }

        if (session.getAttribute("titleSort") == null) {
            session.setAttribute("titleSort", "ASC");
        }

        if (session.getAttribute("sortPriority") == null) {
            session.setAttribute("sortPriority", "rating");
        }

        if (session.getAttribute("numRows") == null) {
            session.setAttribute("numRows", 20);
        }

        if (session.getAttribute("page") == null) {
            session.setAttribute("page", 1);
        }

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection connection = dataSource.getConnection();
             Statement Statement = connection.createStatement()) {

            JsonArray jsonArray = new JsonArray();

            // get query and perform the query
            try (ResultSet resultSet = Statement.executeQuery(getMoviesQuery(session))) {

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