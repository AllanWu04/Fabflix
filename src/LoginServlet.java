import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

@WebServlet(name = "LoginServlet", urlPatterns = "/api/login")
public class LoginServlet extends HttpServlet {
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
        String username = request.getParameter("username"); //Null
        String password = request.getParameter("password"); //Null
        PrintWriter out = response.getWriter();
        /* This example only allows username/password to be test/test
        /  in the real project, you should talk to the database to verify username/password
        */
        JsonObject responseJsonObject = new JsonObject();
        try (Connection connection = dataSource.getConnection();
             Statement Statement = connection.createStatement()){
            String query = "SELECT * FROM customers WHERE email = ?;";
            PreparedStatement prepStatement = connection.prepareStatement(query);
            prepStatement.setString(1, username);
            ResultSet resultSet = prepStatement.executeQuery();
            boolean success = false; //Check if passwords are the same
            String customerId = "";
            if (resultSet.next()) {
                customerId = resultSet.getString("id");
                String customerName = resultSet.getString("email");
                String customerPassword = resultSet.getString("password");
                success = (customerPassword.equals(password) && customerName.equals(username));
            }
            if (success) {
                request.getSession().setAttribute("user", new User(customerId));
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");
            }else{
                responseJsonObject.addProperty("status", "failed");
                responseJsonObject.addProperty("message", "Invalid username/password");
            }
            JsonObject jsonObject = new JsonObject();
            out.write(jsonObject.toString());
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

        /*
        EXAMPLE CODE
        if (username.equals("anteater") && password.equals("123456")) {
            // Login success:
            System.out.println("Login successful");
            // set this user into the session
            request.getSession().setAttribute("user", new User(username));

            responseJsonObject.addProperty("status", "success");
            responseJsonObject.addProperty("message", "success");

        } else {
            // Login fail
            responseJsonObject.addProperty("status", "fail");
            // Log to localhost log
            request.getServletContext().log("Login failed");
            // sample error messages. in practice, it is not a good idea to tell user which one is incorrect/not exist.
            if (!username.equals("anteater")) {
                responseJsonObject.addProperty("message", "user " + username + " doesn't exist");
            } else {
                responseJsonObject.addProperty("message", "incorrect password");
            }
        }
        response.getWriter().write(responseJsonObject.toString());
         */
    }
}
