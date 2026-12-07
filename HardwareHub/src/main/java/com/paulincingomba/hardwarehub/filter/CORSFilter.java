package com.paulincingomba.hardwarehub.filter;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class CORSFilter implements Filter {
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialisation needed
    }
    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {
        HttpServletResponse res = (HttpServletResponse) response;
        HttpServletRequest  req = (HttpServletRequest)  request;
        // Allow any origin to call our API
        res.setHeader("Access-Control-Allow-Origin", "*");
        // Allow these HTTP methods
        res.setHeader("Access-Control-Allow-Methods",
                      "GET, POST, PUT, DELETE, OPTIONS");
        // Allow these request headers
        // login now uses the session cookie, so no custom auth headers are needed
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
        // OPTIONS is a preflight request the browser sends before
        // POST/PUT with custom headers,respond immediately
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        // Pass request on to the JAX-RS resource class
        chain.doFilter(request, response);
    }
    @Override
    public void destroy() {
        // No cleanup needed
    }
}
