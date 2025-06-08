package main.java.movies;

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
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import main.java.login.User;

import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "movies.PaymentServlet", urlPatterns = "/payment")
public class PaymentServlet extends HttpServlet {
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/master");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        String creditNum = request.getParameter("CardNumber");
        String firstName = request.getParameter("FirstName");
        String lastName = request.getParameter("LastName");
        String expirationDate = request.getParameter("Date");
        HttpSession session = request.getSession();
        Map<String, Integer> cartItems = (HashMap<String, Integer>) session.getAttribute("cartItems");
        JsonObject responseJsonObject = new JsonObject();
        try (Connection connection = dataSource.getConnection()) {
            String query = "SELECT * FROM creditcards WHERE id = ? AND firstName = ? AND lastName = ? AND expiration = ?;";
            PreparedStatement prepStatement = connection.prepareStatement(query);
            prepStatement.setString(1, creditNum);
            prepStatement.setString(2, firstName);
            prepStatement.setString(3, lastName);
            prepStatement.setString(4, expirationDate);
            ResultSet resultSet = prepStatement.executeQuery();
            boolean success = false; //Check if credit card exist
            String sale_query = "INSERT INTO sales (customerId, movieId, saleDate) VALUES (?, ?, CURDATE());";
            PreparedStatement insertSale = connection.prepareStatement(sale_query);

            if (resultSet.next()) {//There is an entry in the table; valid credit card info
                User currentUser = (User) session.getAttribute("user");
                int userId = Integer.parseInt(currentUser.getUsername());
                for (Map.Entry<String, Integer> item : cartItems.entrySet()) {
                    String movieId = item.getKey();
                    insertSale.setInt(1, userId);
                    insertSale.setString(2, movieId);
                }
                insertSale.executeUpdate();
                success = true;
            }

            if (success) {
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");
            } else {
                responseJsonObject.addProperty("status", "failed");
                responseJsonObject.addProperty("message", "Invalid credit card");
            }
            out.write(responseJsonObject.toString());
            //Ok status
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
        out.close();
    }
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        HttpSession session = request.getSession();
        Map<String, Integer> cartItems = (Map<String, Integer>) session.getAttribute("cartItems");
        Map<String, Double> itemPrices = (Map<String, Double>) session.getAttribute("itemPrices");

        PrintWriter out = response.getWriter();

        JsonObject jsonObject = new JsonObject();

        double total = 0;

        for(String movieId : cartItems.keySet()) {
            total += cartItems.get(movieId) * itemPrices.get(movieId);
        }

        jsonObject.addProperty("total", total);
        out.write(jsonObject.toString());
        response.setStatus(200);

        out.close();
    }
}