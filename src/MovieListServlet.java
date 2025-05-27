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
import java.sql.*;
import java.util.ArrayList;

import parser.Pair;

@WebServlet(name = "MovieListServlet", urlPatterns = "/movie-list")
public class MovieListServlet extends HttpServlet {

    private static int getThreshold(String token) {
        int len = token.length();
        if (len <= 3) {
            return 0;
        }

        else if (len <= 6)  {
            return 1;
        }

        else if (len <=10) {
            return 2;
        }

        return 3;
    }

    private static Pair<String, ArrayList<Pair<String, String>>> getMoviesQuery(HttpSession session) {
        String where = "";
        ArrayList<Pair<String, String>> values = new ArrayList<>();
        String inputQuery = (String)session.getAttribute("query");

        if (inputQuery != null) {
            String[] tokens = inputQuery.split("\\s+");
            String boolQuery = "";
            for (String token : tokens) {
                if (!token.isBlank()) {
                    boolQuery += "+" + token + "* ";
                }
            }

            if (!boolQuery.isEmpty()) {
                where += " (MATCH(m.title) AGAINST (? IN BOOLEAN MODE) ";
                values.add(new Pair<>("s", boolQuery.trim()));
            }

            for (String token : tokens) {
                if (!token.isBlank()) {
                    int threshold = getThreshold(token);

                    where += " OR m.title COLLATE utf8mb4_general_ci LIKE ? ";
                    values.add(new Pair<>("s", "%" + token.trim() + "%"));

                    where += " OR edth(LOWER(m.title), ?, ?) ";
                    values.add(new Pair<>("s", token));
                    values.add(new Pair<>("i", String.valueOf(threshold)));
                }
            }

            where += ") ";
        }

        else {
            if (session.getAttribute("prefix") != null && !((String)(session.getAttribute("prefix"))).isEmpty()) {
                where += "m.title COLLATE utf8mb4_general_ci LIKE ? ";
                values.add(new Pair<>("s",session.getAttribute("prefix") + "%"));
            }

            else {
                if (session.getAttribute("title") != null && !((String)(session.getAttribute("title"))).isEmpty()) {
                    where += "m.title COLLATE utf8mb4_general_ci LIKE ? ";
                    values.add(new Pair<>("s", "%" + session.getAttribute("title") + "%"));
                }
            }

            if (session.getAttribute("year") != null && !((String)(session.getAttribute("year"))).isEmpty()) {
                if (!where.isEmpty()) {
                    where += "AND ";
                }

                if (((String) (session.getAttribute("year"))).matches("\\d+")) {
                    where += "m.year = ? ";
                    values.add(new Pair<>("i", session.getAttribute("year").toString()));
                }

                else {
                    where += "m.year = -1 ";
                }
            }

            if (session.getAttribute("director")  != null && !((String)(session.getAttribute("director"))).isEmpty()) {
                if(! where.isEmpty()) {
                    where += "AND ";
                }
                where += "m.director COLLATE utf8mb4_general_ci LIKE ? ";
                values.add(new Pair<>("s", "%" + session.getAttribute("director") + "%"));
            }
            if(session.getAttribute("star") != null && !((String)(session.getAttribute("star"))).isEmpty()) {
                if(! where.isEmpty()) {
                    where += "AND ";
                }
                where += "m.id IN ( " +
                        "SELECT sm.movieId " +
                        "FROM stars_in_movies sm " +
                        "INNER JOIN stars s ON sm.starId = s.id " +
                        "WHERE s.name COLLATE utf8mb4_general_ci LIKE ?) ";
                values.add(new Pair<>("s", "%" +session.getAttribute("star") + "%"));
            }

            if (session.getAttribute("prefix") != null && ((String) (session.getAttribute("prefix"))).compareTo("*") == 0) {
                where = "WHERE m.title REGEXP '^[^a-zA-Z0-9]' ";
            }
        }

        if (!where.isEmpty()) {
            where = "WHERE " + where;
        }

        String orderInner = "ORDER BY ";
        String orderOuter = "ORDER BY ";

        String sortPriority = ((String) session.getAttribute("sortPriority"));
        String ratingSort = ((String) session.getAttribute("ratingSort"));
        String titleSort = ((String) session.getAttribute("titleSort"));

        if (sortPriority.compareTo("title") == 0) {
            orderInner += "m.title " + titleSort + ", r.rating " + ratingSort;
            orderOuter += "m.title " + titleSort + ", m.rating " + ratingSort;
        }

        else {
            orderInner += "r.rating " + ratingSort + ", m.title " + titleSort;
            orderOuter += "m.rating " + ratingSort + ", m.title " + titleSort;
        }

        int numRows = (Integer)(session.getAttribute("numRows"));
        int page = (Integer)(session.getAttribute("page"));

        String limit = " LIMIT " + numRows;
        String offset = " OFFSET " + ((page - 1) * numRows);

        String query;

        if (session.getAttribute("genre") != null && !((String)(session.getAttribute("genre"))).isEmpty()) {
            query = "SELECT m.id, m.title, m.`year`, m.director, rating, " +
                    "(" +
                    "SELECT GROUP_CONCAT(DISTINCT CONCAT(lim_g.id, '::', lim_g.`name`) ORDER BY lim_g.`name` ASC SEPARATOR ',,')   " +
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
                    "SELECT GROUP_CONCAT(DISTINCT CONCAT(s.id, '::', s.name) ORDER BY s.appearances DESC, s.`name` ASC SEPARATOR ',,') " +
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

        else {
            query = "SELECT m.id, m.title, m.`year`, m.director, rating, " +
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

        return new Pair<>(query, values);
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

        if (request.getParameter("query") != null && !request.getParameter("query").isBlank()) {
            System.out.println("QUERY");
            session.setAttribute("query", request.getParameter("query"));
            session.setAttribute("genre", null);
            session.setAttribute("prefix", null);
            session.setAttribute("title", null);
            session.setAttribute("year", null);
            session.setAttribute("director", null);
            session.setAttribute("star", null);
        }

        else if (session.getAttribute("query") == null) {
            System.out.println("ELSE");
            if (request.getParameter("genre") != null && !request.getParameter("genre").isEmpty()) {
                session.setAttribute("genre", request.getParameter("genre"));

                session.setAttribute("prefix", null);
                session.setAttribute("title", null);
                session.setAttribute("year", null);
                session.setAttribute("director", null);
                session.setAttribute("star", null);
            }

            else if (request.getParameter("prefix") != null && !request.getParameter("prefix").isEmpty()) {
                session.setAttribute("prefix", request.getParameter("prefix"));

                session.setAttribute("genre", null);
                session.setAttribute("title", null);
                session.setAttribute("year", null);
                session.setAttribute("director", null);
                session.setAttribute("star", null);
            }

            else {
                boolean search = false;
                if (request.getParameter("title") != null && !request.getParameter("title").isEmpty()) {
                    session.setAttribute("title", request.getParameter("title"));
                    search = true;
                }

                if (request.getParameter("year") != null && !request.getParameter("year").isEmpty()) {
                    session.setAttribute("year", request.getParameter("year"));
                    search = true;
                }

                if (request.getParameter("director") != null && !request.getParameter("director").isEmpty()) {
                    session.setAttribute("director", request.getParameter("director"));
                    search = true;
                }

                if (request.getParameter("star") != null && !request.getParameter("star").isEmpty()) {
                    session.setAttribute("star", request.getParameter("star"));
                    search = true;
                }

                if(search) {
                    session.setAttribute("genre", null);
                    session.setAttribute("prefix", null);
                }

                else {
                    PrintWriter out = response.getWriter();
                    out.write(new JsonArray().toString());
                    out.close();
                    response.setStatus(200);

                    return;
                }
            }
        }

        if (request.getParameter("ratingSort") != null && !request.getParameter("ratingSort").isBlank()) {
            session.setAttribute("ratingSort", request.getParameter("ratingSort"));
        }
        else if (session.getAttribute("ratingSort") == null || session.getAttribute("ratingSort").toString().isBlank()) {
            session.setAttribute("ratingSort", "DESC");
        }

        if (request.getParameter("titleSort") != null && !request.getParameter("titleSort").isBlank()) {
            session.setAttribute("titleSort", request.getParameter("titleSort"));
        }
        else if (session.getAttribute("titleSort") == null || session.getAttribute("titleSort").toString().isBlank()) {
            session.setAttribute("titleSort", "ASC");
        }

        if (request.getParameter("sortPriority") != null && !request.getParameter("sortPriority").isBlank()) {
            session.setAttribute("sortPriority", request.getParameter("sortPriority"));
        }
        else if (session.getAttribute("sortPriority") == null || session.getAttribute("sortPriority").toString().isBlank()) {
            session.setAttribute("sortPriority", "rating");
        }

        if (request.getParameter("page") != null && !request.getParameter("page").isBlank()) {
            try {
                int page = Integer.parseInt(request.getParameter("page"));
                session.setAttribute("page", page);
            }

            catch (NumberFormatException e) {
                session.setAttribute("page", 1);
            }

        }
        else if (session.getAttribute("page") == null || session.getAttribute("page").toString().isBlank()) {
            session.setAttribute("page", 1);
        }

        if (request.getParameter("numRows") != null && !request.getParameter("numRows").isBlank()) {
            try {
                int numRows = Integer.parseInt(request.getParameter("numRows"));
                session.setAttribute("numRows", numRows);
            }

            catch (NumberFormatException e) {
                session.setAttribute("numRows", 10);
            }
        }
        else if (session.getAttribute("numRows") == null || session.getAttribute("numRows").toString().isBlank()) {
            session.setAttribute("numRows", 10);
        }

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        // Get a connection from dataSource and let resource manager close the connection after usage.
        Pair<String, ArrayList<Pair<String, String>>> query = getMoviesQuery(session);

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.getKey())) {

            for (int i = 1; i <= query.getValue().size(); ++i) {
                if (query.getValue().get(i - 1).getKey().equals("s")) {
                    statement.setString(i, query.getValue().get(i - 1).getValue());
                }

                else {
                    statement.setInt(i, Integer.parseInt(query.getValue().get(i - 1).getValue()));
                }
            }

            JsonArray jsonArray = new JsonArray();

            // get query and perform the query
            try (ResultSet resultSet = statement.executeQuery()) {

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