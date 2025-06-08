package main.java.movies;

import com.google.gson.JsonObject;
import org.jasypt.util.password.StrongPasswordEncryptor;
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

@WebServlet(name = "DashboardServlet", urlPatterns = "/api/dashboard")
public class DashboardLoginServlet extends HttpServlet {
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
        String gRecaptchaResponse = request.getParameter("g-recaptcha-response");
        PrintWriter out = response.getWriter();
        /* This example only allows username/password to be test/test
        /  in the real project, you should talk to the database to verify username/password
        */
        try{
            RecaptchaVerifyUtils.verify(gRecaptchaResponse);
        }catch (Exception e){
            JsonObject error = new JsonObject();
            error.addProperty("message","Failed to verify recaptcha");
            error.addProperty("status","fail");
            out.write(error.toString());
            out.close();
            return;
        }
        JsonObject responseJsonObject = new JsonObject();
        try (Connection connection = dataSource.getConnection();
             Statement Statement = connection.createStatement()){
            String query = "SELECT * FROM employees WHERE email = ?;";
            PreparedStatement prepStatement = connection.prepareStatement(query);
            prepStatement.setString(1, username);
            ResultSet resultSet = prepStatement.executeQuery();
            boolean success = false; //Check if passwords are the same
            String customerId = "";
            if (resultSet.next()) {
                String customerName = resultSet.getString("email");
                String customerPassword = resultSet.getString("password");
                success = new StrongPasswordEncryptor().checkPassword(password, customerPassword) && username.equals(customerName);
            }
            if (success) {
                request.getSession().setAttribute("employee", new Employee(customerId));
                /*
                request.getSession().setAttribute("page", 1);
                request.getSession().setAttribute("numRows", 20);
                request.getSession().setAttribute("titleSort", "ASC");
                request.getSession().setAttribute("ratingSort", "DESC");
                request.getSession().setAttribute("sortPriority", "rating");
                */
                responseJsonObject.addProperty("status", "success");
                responseJsonObject.addProperty("message", "success");
            }else{
                responseJsonObject.addProperty("status", "failed");
                responseJsonObject.addProperty("message", "Invalid username/password");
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
