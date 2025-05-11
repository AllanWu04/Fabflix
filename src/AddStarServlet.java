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
import java.util.Random;
import java.util.UUID;

@WebServlet(name = "AddStarServlet", urlPatterns = "/api/addStar")
public class AddStarServlet extends HttpServlet {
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
        String starName = request.getParameter("starname"); //Null
        String birthYear = request.getParameter("birthyear"); //Null
        String starId = "nm";
        //System.out.println(starName);
        //System.out.println(birthYear);
        PrintWriter out = response.getWriter();
        /* This example only allows username/password to be test/test
        /  in the real project, you should talk to the database to verify username/password
        */
        JsonObject responseJsonObject = new JsonObject();
        try (Connection connection = dataSource.getConnection();
             Statement Statement = connection.createStatement()){
            String query = "INSERT INTO stars (id, name, birthyear) VALUES (?, ?, ?);";
            PreparedStatement prepStatement = connection.prepareStatement(query);
            Random rand = new Random();
            int randomNum = rand.nextInt(90000000) + 10000000;
            starId += Integer.toString(randomNum);
            prepStatement.setString(1, starId);
            prepStatement.setString(2, starName);
            if (birthYear != null && !birthYear.isEmpty()) {
                prepStatement.setInt(3, Integer.parseInt(birthYear));
            }else{
                prepStatement.setNull(3, java.sql.Types.INTEGER);
            }
            prepStatement.executeUpdate();
            responseJsonObject.addProperty("starId", starId);
            responseJsonObject.addProperty("status", "success");
            responseJsonObject.addProperty("message", "success");
            out.write(responseJsonObject.toString());
            //Ok status
            response.setStatus(200);
        } catch (SQLException e){
            // Handle SQL errors
            // Write error message JSON object to output
            System.out.println("We are getting an sql exception.");
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        }
        out.close();

    }
}
