package main.java.movies;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import io.jsonwebtoken.Claims;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

import java.sql.SQLException;

@WebServlet(name = "movies.HomeServlet", urlPatterns = "/home")
public class HomeServlet extends HttpServlet {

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
        session.setAttribute("query", null);
        session.setAttribute("genre", null);
        session.setAttribute("prefix", null);
        session.setAttribute("title", null);
        session.setAttribute("year", null);
        session.setAttribute("director", null);
        session.setAttribute("star", null);
        session.setAttribute("page", 1);
        session.setAttribute("numRows", 10);
        session.setAttribute("ratingSort", "DESC");
        session.setAttribute("titleSort", "ASC");
        session.setAttribute("sortPriority", "rating");

        // Output stream to STDOUT
        PrintWriter out = response.getWriter();

        Integer accessCount = (Integer) session.getAttribute("accessCount");

        if (accessCount == null) {
            accessCount = 0;
        }
        else {
            accessCount++;
        }

        session.setAttribute("accessCount", accessCount);

        Claims claims = (Claims) request.getAttribute("claims");
        String loginTime = claims.get("loginTime", String.class);
        System.out.println("HomeServlet: user " + claims.getSubject() + ", login time: " + loginTime + ", accessCount: " + accessCount);


        // Get a connection from dataSource and let resource manager close the connection after usage.
        try (Connection connection = dataSource.getConnection();
             Statement Statement = connection.createStatement()) {

            JsonArray jsonArray = new JsonArray();

            // get query and perform the query
            try (ResultSet resultSet = Statement.executeQuery("SELECT g.id, g.name FROM genres g")) {

                // Iterate through each row of resultSet
                while (resultSet.next()) {
                    String genreId = resultSet.getString("g.id");
                    String genreName = resultSet.getString("g.name");

                    // Create a JsonObject based on the data we retrieve from resultSet
                    JsonObject jsonObject = new JsonObject();

                    jsonObject.addProperty("genreId", genreId);
                    jsonObject.addProperty("genreName", genreName);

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