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

@WebServlet("/api/reset-password")
public class ResetPasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Updated CORS method - dynamic + whitelisted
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
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setHeader("Access-Control-Max-Age", "3600"); // Cache preflight 1 hour
    }

    // RESET PASSWORD - updated call
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(request, response); // Updated call
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // READ JSON
        StringBuilder json = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            json.append(line);
        }
        UserDTO user = new Gson().fromJson(json.toString(), UserDTO.class);
        // VALIDATION
        if (user.getUserName() == null || user.getUserName().isEmpty()
                || user.getSecurityAnswer() == null || user.getSecurityAnswer().isEmpty()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            Map<String, String> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Username, security answer, and new password are required");
            response.getWriter().write(new Gson().toJson(error));
            return;
        }
        // CALL SERVICE
        UserService userService = new UserService();
        boolean isReset = userService.resetPassword(
                user.getUserName(),
                user.getSecurityAnswer(),
                user.getPassword()
        );
        Map<String, String> jsonResponse = new HashMap<>();
        if (isReset) {
            jsonResponse.put("status", "success");
            jsonResponse.put("message", "Password reset successfully");
            response.setStatus(HttpServletResponse.SC_OK);
        }
        else {
            jsonResponse.put("status", "error");
            jsonResponse.put("message", "Invalid username or security answer");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
        response.getWriter().write(new Gson().toJson(jsonResponse));
    }

    // PREFLIGHT SUPPORT - updated call
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        setCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}