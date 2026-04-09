package com.zxl.soft.werewolves.web;

import org.eclipse.jetty.servlet.DefaultServlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class StaticFileServlet extends DefaultServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        
        try {
            if ("/".equals(path) || "/index.html".equals(path)) {
                serveHtml(response);
            } else if ("/style.css".equals(path)) {
                serveFile(response, "html/style.css", "text/css");
            } else if ("/app.js".equals(path)) {
                serveFile(response, "html/app.js", "application/javascript");
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
    
    private void serveHtml(HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        Path htmlPath = Paths.get("src/main/resources/html/index.html");
        if (Files.exists(htmlPath)) {
            String html = Files.readString(htmlPath);
            response.getWriter().write(html);
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }
    
    private void serveFile(HttpServletResponse response, String resourcePath, String contentType) 
            throws IOException {
        Path path = Paths.get("src/main/resources/" + resourcePath);
        if (Files.exists(path)) {
            response.setContentType(contentType);
            Files.copy(path, response.getOutputStream());
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}
