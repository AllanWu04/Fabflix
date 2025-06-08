package main.java.common;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Servlet Filter implementation class common.LoginFilter
 */
@WebFilter(filterName = "common.LoginFilter", urlPatterns = "/*")
public class LoginFilter implements Filter {
    private final ArrayList<String> allowedURIs = new ArrayList<>();

    /**
     * @see Filter#doFilter(ServletRequest, ServletResponse, FilterChain)
     */
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        System.out.println("common.LoginFilter: " + httpRequest.getRequestURI());

        // Check if this URL is allowed to access without logging in
        if (this.isUrlAllowedWithoutLogin(httpRequest.getRequestURI())) {
            // Keep default action: pass along the filter chain
            chain.doFilter(request, response);
            return;
        }

        String token = JwtUtil.getCookieValue(httpRequest, "jwtToken");
        Claims claims = JwtUtil.validateToken(token);

        if (claims != null) {
            httpRequest.setAttribute("claims", claims);

            chain.doFilter(request, response);
        } else {
            httpResponse.sendRedirect("login.html");
            return;
        }

        //If the link we are trying to go to contains employee in url
        if (httpRequest.getRequestURI().contains("employee")) {
            if (httpRequest.getSession().getAttribute("employee") == null) {
                httpResponse.sendRedirect("_dashboard.html");
                return;
            }
            else{
                chain.doFilter(request, response);
                return;
            }
        }
        // Redirect to login page if the "user" attribute doesn't exist in session
        if (httpRequest.getSession().getAttribute("user") == null) {
            if (httpRequest.getSession().getAttribute("employee") != null) { //Occurs when u login to employee without going to user first or u login to employee then go to user
                chain.doFilter(request, response);
            }else{
                httpResponse.sendRedirect("login.html");
            }
        }else{
            chain.doFilter(request, response);
        }
        // Redirect to employee login page if the "employee" attribute doesn't exist in session

    }

    private boolean isUrlAllowedWithoutLogin(String requestURI) {
        /*
         Setup your own rules here to allow accessing some resources without logging in
         Always allow your own login related requests(html, js, servlet, etc..)
         You might also want to allow some CSS files, etc..
         */
        return allowedURIs.stream().anyMatch(requestURI.toLowerCase()::endsWith);
    }

    public void init(FilterConfig fConfig) {
        allowedURIs.add("login.html");
        allowedURIs.add("login.js");
        allowedURIs.add("api/login");
        allowedURIs.add("_dashboard.html");
        allowedURIs.add("_dashboard.js");
        allowedURIs.add("api/dashboard");
    }

    public void destroy() {
        // ignored.
    }

}