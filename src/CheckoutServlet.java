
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
import java.util.stream.Collectors;

@WebServlet(name = "CheckoutServlet", urlPatterns = "/checkout")
public class CheckoutServlet extends HttpServlet {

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

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();

        if(session.getAttribute("cartItems") == null) {
            session.setAttribute("cartItems", new HashMap<String, Integer>());
        }

        if (session.getAttribute("itemPrices") == null) {
            session.setAttribute("itemPrices", new HashMap<String, Double>());
        }

        request.getServletContext().log("editing cart items");

        Map<String, Integer> cartItems = (HashMap<String,Integer>) (session.getAttribute("cartItems"));
        Map<String, Double> itemPrices = (HashMap<String, Double>) (session.getAttribute("itemPrices"));

        synchronized (cartItems) { synchronized (itemPrices) {
            String action = request.getParameter("action");
            String movieId = request.getParameter("movieId");
            
            switch (action) {
                case "add":
                    cartItems.put(movieId, cartItems.getOrDefault(movieId, 0) + 1);
                    if (! itemPrices.containsKey(movieId)) {
                        itemPrices.put(movieId, Math.round(Math.random() * 10000) / 100.0);
                    }

                    response.setStatus(200);
                    break;
                case "remove":
                    int currQuantity = cartItems.getOrDefault(movieId, 0);

                    if (currQuantity == 1) {
                        cartItems.remove(movieId);

                        response.setStatus(200);
                    } else if (currQuantity > 1) {
                        cartItems.put(movieId, cartItems.get(movieId) - 1);

                        response.setStatus(200);
                    } else {
                        response.setStatus(500);
                    }
                    break;
                case "delete":
                    if (cartItems.containsKey(movieId)) {
                        cartItems.remove(movieId);

                        response.setStatus(200);
                    } else {
                        response.setStatus(500);
                    }
                    break;
                default:
                    response.setStatus(500);
                    break;
            }
        }}
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json"); // Response mime type

        HttpSession session = request.getSession();

        if (session.getAttribute("cartItems") == null) {
            session.setAttribute("cartItems", new HashMap<String, Integer>());
        }

        if (session.getAttribute("itemPrices") == null) {
            session.setAttribute("itemPrices", new HashMap<String, Double>());
        }

        request.getServletContext().log("editing cart items");

        Map<String, Integer> cartItems = (HashMap<String, Integer>) (session.getAttribute("cartItems"));
        Map<String, Double> itemPrices = (HashMap<String, Double>) (session.getAttribute("itemPrices"));

        PrintWriter out = response.getWriter();

        synchronized (cartItems) { synchronized (itemPrices) {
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
                for (int i = 0; i < movieids.size(); i++) {
                    statement.setString(i + 1, movieids.get(i));
                }
                if(cartItems.isEmpty()) {
                    JsonArray jsonArray = new JsonArray();

                    // Log to localhost log
                    request.getServletContext().log("getting " + jsonArray.size() + " results");

                    // Write JSON string to output
                    out.write(jsonArray.toString());

                    // Set response status to 200 (OK)
                    response.setStatus(200);

                    return;
                }

                // get query and perform the query
                try (ResultSet resultSet = statement.executeQuery()) {

                    JsonArray jsonArray = new JsonArray();

                    while (resultSet.next()) {
                        // Create a JsonObject based on the data we retrieve from resultSet
                        String movieId = resultSet.getString("m.id");
                        String movieTitle = resultSet.getString("m.title");
                        //double moviePrice = Double.parseDouble(resultSet.getString("price"));

                        JsonObject jsonObject = new JsonObject();

                        jsonObject.addProperty("movieId", movieId);
                        jsonObject.addProperty("movieTitle", movieTitle);
                        //jsonObject.addProperty("price", moviePrice);
                        jsonObject.addProperty("price", itemPrices.get(movieId));
                        jsonObject.addProperty("quantity", cartItems.get(movieId));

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
            }

            finally {
                out.close();
            }
        }}
    }
}