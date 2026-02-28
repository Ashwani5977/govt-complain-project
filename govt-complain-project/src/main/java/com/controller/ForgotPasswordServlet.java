package com.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.dto.UserDTO;
import com.google.gson.Gson;
import com.service.UserService;

@WebServlet("/api/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Updated CORS method - now dynamic + whitelisted
    private void setCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        String allowedOrigin = "https://govt-project-kpaw.onrender.com";
        
        // Only allow if origin matches your frontend (prevents open relay)
        if (origin != null && 
            (origin.equals(allowedOrigin) || 
             origin.equals("http://localhost:3000"))) {  // keep local dev working
            response.setHeader("Access-Control-Allow-Origin", origin);
        }
        // else: no header = browser will block (secure default)

        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setHeader("Access-Control-Max-Age", "3600"); // Cache preflight 1 hour
    }

    // MODIFY doPost - updated call
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(request, response); // Updated call
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // Read JSON from request
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        UserDTO userRequest = new Gson().fromJson(json.toString(), UserDTO.class);
        Map<String, Object> jsonResponse = new HashMap<>();
        // Validate input
        if (userRequest.getUserName() == null || userRequest.getUserName().isEmpty()
                || userRequest.getSecurityAnswer() == null || userRequest.getSecurityAnswer().isEmpty()) {
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Username and security answer are required");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(new Gson().toJson(jsonResponse));
            return;
        }
        UserService userService = new UserService();
        String password = userService.getPasswordBySecurityAnswer(
                userRequest.getUserName(),
                userRequest.getSecurityAnswer()
        );
        if (password != null) {
            jsonResponse.put("status", "success");
            jsonResponse.put("message", "User verified");
            jsonResponse.put("password", password);
            System.out.println("DEBUG: Forgot password successful for username='"
                    + userRequest.getUserName() + "'");
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Invalid username or security answer");
            System.out.println("DEBUG: Forgot password failed for username='"
                    + userRequest.getUserName() + "'");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
        response.getWriter().write(new Gson().toJson(jsonResponse));
    }

    // PREFLIGHT - updated call
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}