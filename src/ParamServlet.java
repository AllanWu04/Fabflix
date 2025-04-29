import com.google.gson.JsonObject;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;


@WebServlet("/param")
public class ParamServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");

        HttpSession session = request.getSession();
        String url = "movie-list.html?";

        url += "genre=";
        if (session.getAttribute("genre") != null && ! session.getAttribute("genre").toString().isEmpty()) {
            url += session.getAttribute("genre").toString();
        }

        url += "&prefix=";
        if (session.getAttribute("prefix") != null && ! session.getAttribute("prefix").toString().isEmpty()) {
            url += session.getAttribute("prefix").toString();
        }

        url += "&title=";
        if (session.getAttribute("title") != null && ! session.getAttribute("title").toString().isEmpty()) {
            url += session.getAttribute("title").toString();
        }

        url += "&year=";
        if (session.getAttribute("year") != null && ! session.getAttribute("year").toString().isEmpty()) {
            url += session.getAttribute("year").toString();
        }

        url += "&director=";
        if (session.getAttribute("director") != null && ! session.getAttribute("director").toString().isEmpty()) {
            url += session.getAttribute("director").toString();
        }

        url += "&star=";
        if (session.getAttribute("star") != null && ! session.getAttribute("star").toString().isEmpty()) {
            url += session.getAttribute("star").toString();
        }

        url += "&ratingSort=";
        if (session.getAttribute("ratingSort") != null && ! session.getAttribute("ratingSort").toString().isEmpty()) {
            url += session.getAttribute("ratingSort").toString();
        }
        else {
            url += "DESC";
        }

        url += "&titleSort=";
        if (session.getAttribute("titleSort") != null && ! session.getAttribute("titleSort").toString().isEmpty()) {
            url += session.getAttribute("titleSort").toString();
        }
        else {
            url += "ASC";
        }

        url += "&sortPriority=";
        if (session.getAttribute("sortPriority") != null && ! session.getAttribute("sortPriority").toString().isEmpty()) {
            url += session.getAttribute("sortPriority").toString();
        }
        else {
            url += "rating";
        }

        url += "&page=";
        if (session.getAttribute("page") != null ) {
            url += (Integer) session.getAttribute("page");
        }

        url += "&numRows=";
        if (session.getAttribute("numRows") != null) {
            url += (Integer) session.getAttribute("numRows");
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("url", url);

        PrintWriter out = response.getWriter();
        out.write(jsonObject.toString());

        response.setStatus(200);
    }
}
