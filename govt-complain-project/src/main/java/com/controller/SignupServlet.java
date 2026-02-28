package com.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.dto.UserDTO;
import com.google.gson.Gson;
import com.service.UserService;

@WebServlet("/api/signup")
public class SignupServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Updated CORS method - now dynamic + whitelisted
    private void setCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        String origin = request.getHeader("Origin");
        String allowedOrigin = "https://govt-project-kpaw.onrender.com";
        // Only allow if origin matches your frontend (or localhost for dev)
        if (origin != null && 
            (origin.equals(allowedOrigin) || 
             origin.equals("http://localhost:3000"))) {
            response.setHeader("Access-Control-Allow-Origin", origin);
        }
        // else: no header set → browser will block (secure default)

        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Max-Age", "3600"); // cache preflight 1 hour
    }

    // Handle preflight - updated call
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        System.out.println("[SignupServlet] OPTIONS preflight request received");
        setCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    // Handle POST signup - updated call
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("[SignupServlet] POST signup request received");
        setCorsHeaders(request, response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // Read JSON body
        StringBuilder json = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
        }
        System.out.println("[SignupServlet] Received JSON: " + json.toString());
        UserDTO user = new Gson().fromJson(json.toString(), UserDTO.class);
        // Validate input
        if (user.getUserName() == null || user.getUserName().trim().isEmpty() ||
            user.getName() == null || user.getName().trim().isEmpty() ||
            user.getPassword() == null || user.getPassword().trim().isEmpty() ||
            user.getSecurityAnswer() == null || user.getSecurityAnswer().trim().isEmpty()) {
            System.out.println("[SignupServlet] Validation failed: missing fields");
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "All fields are required");
            response.getWriter().write(new Gson().toJson(error));
            return;
        }
        UserService userService = new UserService();
        boolean isRegistered = userService.registerUser(user);
        System.out.println("[SignupServlet] Registration result: " + isRegistered);
        Map<String, String> res = new HashMap<>();
        if (isRegistered) {
            res.put("status", "success");
            res.put("message", "User registered successfully");
            response.setStatus(HttpServletResponse.SC_OK);
        } else {
            res.put("status", "error");
            res.put("message", "Username already taken");
            response.setStatus(HttpServletResponse.SC_CONFLICT);
        }
        response.getWriter().write(new Gson().toJson(res));
        System.out.println("[SignupServlet] Response sent: " + new Gson().toJson(res));
    }
}