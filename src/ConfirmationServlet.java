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
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@WebServlet(name = "ConfirmationServlet", urlPatterns = "/api/confirmation")
public class ConfirmationServlet extends HttpServlet {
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

        Map<String, Integer> cartItems = (HashMap<String, Integer>) (session.getAttribute("cartItems")); //Id and Amount
        Map<String, Double> itemPrices = (HashMap<String, Double>) (session.getAttribute("itemPrices")); //Id and Price

        PrintWriter out = response.getWriter();

        JsonObject result = new JsonObject();

        if (cartItems == null){
            result.addProperty("status", "No cart items error");
            result.addProperty("message", "No cart items found");
        }else{
            ArrayList<String> movieids = new ArrayList<>(cartItems.keySet());
            StringBuilder query = new StringBuilder("SELECT m.id, m.title FROM movies m WHERE m.id IN (");
            for (int i = 0; i < movieids.size(); i++) {
                query.append("?");
                if (i < movieids.size() - 1) {
                    query.append(",");
                }
            }
            query.append(") ORDER BY m.title;");
            try (Connection connection = dataSource.getConnection();
                PreparedStatement statement = connection.prepareStatement(query.toString())) {
                // get query and perform the query
                for (int i = 0; i < cartItems.size(); i++) {
                    statement.setString(i + 1, movieids.get(i));
                }

                try (ResultSet resultSet = statement.executeQuery()) {
                    JsonArray jsonArray = new JsonArray();

                    while (resultSet.next()) {
                        // Create a JsonObject based on the data we retrieve from resultSet
                        String movieId = resultSet.getString("m.id");
                        String movieTitle = resultSet.getString("m.title");
                        //double moviePrice = Double.parseDouble(resultSet.getString("price"));

                        JsonObject jsonObject = new JsonObject();

                        Statement statement2 = connection.createStatement();
                        ResultSet rD = statement2.executeQuery("SELECT id FROM sales ORDER BY id DESC LIMIT 1;");
                        if(rD.next()) {
                            jsonObject.addProperty("saleId", rD.getString("id"));
                        }
                        jsonObject.addProperty("movieTitle", movieTitle);
                        jsonObject.addProperty("price", itemPrices.get(movieId));
                        jsonObject.addProperty("quantity", cartItems.get(movieId));

                        jsonArray.add(jsonObject);
                    }

                    // Log to localhost log
                    request.getServletContext().log("getting " + jsonArray.size() + " results");

                    // Write JSON string to output
                    out.write(jsonArray.toString());

                    session.setAttribute("cartItems", new HashMap<String, Integer>());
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
            }finally{
                out.close();
            }
        }
    }
}