import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "CheckoutServlet", urlPatterns = "/api/checkout")
public class CheckoutServlet extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        HttpSession session = request.getSession();
        JsonObject jsonResponse = new JsonObject();
        PrintWriter out = response.getWriter();
        JsonArray totalItems = new JsonArray();
        ArrayList<Map<String, String>> sessionItems = (ArrayList<Map<String, String>>) session.getAttribute("sessionItems");
        if (sessionItems == null) {
            sessionItems = new ArrayList<Map<String, String>>();
        }
        //Log to localhost log
        request.getServletContext().log("getting" + sessionItems.size() + " items");
        for (Map<String, String> item : sessionItems) {
            JsonObject itemJson = new JsonObject();
            itemJson.addProperty("id", item.get("id"));
            itemJson.addProperty("name", item.get("name"));
            totalItems.add(itemJson);
        }
        jsonResponse.add("items", totalItems);
        //Write to jsonResponse obj
        out.write(jsonResponse.toString());
        out.close();
    }

    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        String title = request.getParameter("title");
        String remove = request.getParameter("remove");
        String operation = request.getParameter("operation");
        String decrement = "decrement";
        response.setContentType("application/json");
        HttpSession session = request.getSession();
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();
        JsonArray totalItems = new JsonArray();
        ArrayList<Map<String, String>> sessionItems = (ArrayList<Map<String, String>>) session.getAttribute("sessionItems");
        if (sessionItems == null) {
            sessionItems = new ArrayList<Map<String, String>>();
        }
        if (remove != null) {//Delete Item
            for (Map<String, String> item : sessionItems) {
                if (id.equals(item.get("id"))) {
                    sessionItems.remove(item);
                }
            }
        }else if (decrement.equals(operation)) { //Decrement Item
            for (Map<String, String> item : sessionItems) {
                if (id.equals(item.get("id"))) {
                    sessionItems.remove(item);
                    break;
                }
            }
        }else{//Add Item to Cart
            synchronized (sessionItems) {
                sessionItems.add(Map.of("id", id, "name", title));
            }
        }
        session.setAttribute("sessionItems", sessionItems);

        request.getServletContext().log("getting" + sessionItems.size() + " items");
        for (Map<String, String> item : sessionItems) {
            JsonObject itemJson = new JsonObject();
            itemJson.addProperty("id", item.get("id"));
            itemJson.addProperty("name", item.get("name"));
            totalItems.add(itemJson);
        }
        jsonResponse.add("items", totalItems);
        out.write(jsonResponse.toString());
        out.close();
    }
}
