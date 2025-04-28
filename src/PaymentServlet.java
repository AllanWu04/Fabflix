import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "PaymentServlet", urlPatterns = "/api/payment")
public class PaymentServlet extends HttpServlet {
    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        String creditNum = request.getParameter("creditCardId");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String expirationDate = request.getParameter("expiration");
        HttpSession session = request.getSession();
        int customerId = Integer.parseInt(request.getParameter("customerId"));
        Map<String, Integer> cartItems = (HashMap<String, Integer>) session.getAttribute("sessionItems");
        JsonObject responseJsonObject = new JsonObject();
        try (Connection connection = dataSource.getConnection();
            Statement Statement = connection.createStatement()){
            String query = "SELECT * FROM creditcards WHERE id = ? AND firstName = ? AND lastName = ? AND expiration = ?;";
            PreparedStatement prepStatement = connection.prepareStatement(query);
            prepStatement.setString(1, creditNum);
            prepStatement.setString(2, firstName);
            prepStatement.setString(3, lastName);
            prepStatement.setString(4, expirationDate);
            ResultSet resultSet = prepStatement.executeQuery();
            boolean success = false; //Check if credit card exist
            if (resultSet.next()) {//Crdit card valid, insert to sales
                String sale_query = "INSERT INTO sales (customerId, movieId, saleDate) VALUES (?, ?, CURDATE());";
                PreparedStatement insertSale = connection.prepareStatement(sale_query);
                User currentUser = (User) session.getAttribute("user");
                int userId = Integer.parseInt(currentUser.getUsername());
                for (Map.Entry<String, Integer> item : cartItems.entrySet()) {
                    String movieId = item.getKey();
                    insertSale.setString(1, movieId);
                    insertSale.setInt(2, userId);
                }
                insertSale.executeUpdate();
                session.setAttribute("sessionItems", new HashMap<String, Integer>());
                success = true;
            }
            if (success){
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");
            }else{
                responseJsonObject.addProperty("status", "failed");
                responseJsonObject.addProperty("message", "Invalid credit card");
            }
            out.write(responseJsonObject.toString());
            //Ok status
            response.setStatus(200);
        } catch (SQLException e){
            // Handle SQL errors
            // Write error message JSON object to output
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        }
        out.close();

    }
}
