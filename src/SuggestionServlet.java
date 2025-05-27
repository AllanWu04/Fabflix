import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import parser.Pair;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

@WebServlet(name = "SuggestionServlet", urlPatterns = "/suggestion")
public class SuggestionServlet extends HttpServlet {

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

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            // setup the response json arrray
            JsonArray jsonArray = new JsonArray();

            // get the query string from parameter
            String input = request.getParameter("query");

            // return the empty json array if query is null or empty
            if (input == null || input.trim().isEmpty()) {
                response.getWriter().write(jsonArray.toString());
                return;
            }

            String where = "";
            ArrayList<Pair<String, String>> values = new ArrayList<>();

            String[] tokens = input.split("\\s+");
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

            where += " WHERE " + where + ") ";

            // Output stream to STDOUT
            PrintWriter out = response.getWriter();

            String query = "SELECT id, title FROM movies " + where + " ORDER BY title LIMIT 10 ";

            try (Connection connection = dataSource.getConnection(); PreparedStatement statement = connection.prepareStatement(query)) {
                for (int i = 1; i <= values.size(); ++i) {
                    if (values.get(i - 1).getKey().equals("s")) {
                        statement.setString(i, values.get(i - 1).getValue());
                    }

                    else {
                        statement.setInt(i, Integer.parseInt(values.get(i - 1).getValue()));
                    }
                }

                // get query and perform the query
                try (ResultSet resultSet = statement.executeQuery()) {

                    // Iterate through each row of resultSet
                    while (resultSet.next()) {

                        String movieId = resultSet.getString("id");
                        String movieTitle = resultSet.getString("title");

                        jsonArray.add(generateJsonObject(movieId, movieTitle));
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

            response.getWriter().write(jsonArray.toString());
        } catch (Exception e) {
            System.out.println(e);
            response.sendError(500, e.getMessage());
        }
    }

    private static JsonObject generateJsonObject(String movieId, String movieTitle) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("value", movieTitle);

        JsonObject additionalDataJsonObject = new JsonObject();
        additionalDataJsonObject.addProperty("id", movieId);

        jsonObject.add("data", additionalDataJsonObject);
        return jsonObject;
    }
}
