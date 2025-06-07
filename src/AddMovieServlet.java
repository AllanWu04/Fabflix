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

@WebServlet(name = "AddMovieServlet", urlPatterns = "/api/addMovie")
public class AddMovieServlet extends HttpServlet {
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
        String movieTitle = request.getParameter("movieName");
        String movieYear = request.getParameter("year");
        String movieDirector = request.getParameter("director");
        String movieStar = request.getParameter("starName");
        String movieStarBirth = request.getParameter("birthyear");
        String movieGenre = request.getParameter("genre");

        PrintWriter out = response.getWriter();
        /* This example only allows username/password to be test/test
        /  in the real project, you should talk to the database to verify username/password
        */
        JsonObject responseJsonObject = new JsonObject();
        try (Connection connection = dataSource.getConnection();
             Statement Statement = connection.createStatement()){
            String query = "CALL add_movie(?, ?, ?, ?, ?, ?);";
            PreparedStatement prepStatement = connection.prepareStatement(query);
            prepStatement.setString(1, movieTitle);
            prepStatement.setInt(2, Integer.parseInt(movieYear));
            prepStatement.setString(3, movieDirector);
            prepStatement.setString(4, movieStar);
            if (movieStarBirth == null || movieStarBirth.isEmpty()) {
                prepStatement.setNull(5, java.sql.Types.INTEGER);
            }else{
                prepStatement.setInt(5, Integer.parseInt(movieStarBirth));
            }
            prepStatement.setString(6, movieGenre);
            ResultSet rs = prepStatement.executeQuery();
            if (rs.next()) {
                responseJsonObject.addProperty("info", rs.getString("status"));
            }
            responseJsonObject.addProperty("status", "success");
            responseJsonObject.addProperty("message", "success");
            out.write(responseJsonObject.toString());
            //Ok status
            response.setStatus(200);
        } catch (SQLException e){
            // Handle SQL errors
            // Write error message JSON object to output
            System.out.println("We are getting an sql exception.");
            System.out.println(e.getMessage());
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("errorMessage", e.getMessage());
            out.write(jsonObject.toString());
            // Set response status to 500 (Internal Server Error)
            response.setStatus(500);
        }
        out.close();

    }
}
