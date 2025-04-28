import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "CheckoutServlet", urlPatterns = "/checkout")
public class CheckoutServlet extends HttpServlet {
    // Create a dataSource which registered in web.
    private DataSource dataSource;

    public void init(ServletConfig config) {
        try {
            dataSource = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/moviedb");
        } catch (NamingException e) {
            e.printStackTrace();
        }
    }

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        HttpSession session = request.getSession();
        JsonObject jsonResponse = new JsonObject();
        PrintWriter out = response.getWriter();
        JsonArray totalItems = new JsonArray();
        Map<String, Integer> sessionItems = (HashMap<String, Integer>) session.getAttribute("sessionItems");
        if (sessionItems == null) {
            sessionItems = new HashMap<String, Integer>();
        }
        //Log to localhost log
        request.getServletContext().log("getting" + sessionItems.size() + " items");
        for (Map.Entry<String, Integer> item : sessionItems.entrySet()) {
            JsonObject itemJson = new JsonObject();
            itemJson.addProperty("movieId", item.getKey());
            itemJson.addProperty("movieTitle", item.getKey());
            itemJson.addProperty("quant", item.getValue());
            itemJson.addProperty("price", 15); //Price of each movie
            totalItems.add(itemJson);
        }
        jsonResponse.add("items", totalItems);
        //Write to jsonResponse obj
        out.write(jsonResponse.toString());
        out.close();
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        HttpSession session = request.getSession();
        String movieId = request.getParameter("movieId");
        String modify = request.getParameter("modify"); //Possible actions are add/delete/update
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();
        JsonArray totalItems = new JsonArray();
        Map<String, Integer> sessionItems = (HashMap<String, Integer>) session.getAttribute("sessionItems");
        if (sessionItems == null) {
            sessionItems = new HashMap<String, Integer>();
            session.setAttribute("sessionItems", sessionItems);
        }
        synchronized (sessionItems) {
            if (modify.equals("add")){ //Add Movie to The Cart First Time
                sessionItems.put(movieId, sessionItems.getOrDefault(movieId, 0) + 1);

            }else if (modify.equals("delete")){//Clicked Delete Button
                sessionItems.remove(movieId);

            }else if (modify.equals("update")){//Clicked + or - button
                int quant = Integer.parseInt(request.getParameter("quant"));

                if (quant == 0){
                    sessionItems.remove(movieId);

                }else{
                    sessionItems.put(movieId, quant);

                }
            }
            response.setStatus(200);
        }
        request.getServletContext().log("getting" + sessionItems.size() + " items");
        for (Map.Entry<String, Integer> item : sessionItems.entrySet()) {
            JsonObject itemJson = new JsonObject();
            itemJson.addProperty("movieId", item.getKey());
            itemJson.addProperty("quant", item.getValue());
            itemJson.addProperty("price", 15); //Price of each movie
            totalItems.add(itemJson);
        }

        jsonResponse.add("items", totalItems);
        out.write(jsonResponse.toString());
        out.close();
    }
}
