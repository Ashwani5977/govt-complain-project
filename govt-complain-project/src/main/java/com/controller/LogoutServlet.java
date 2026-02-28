package com.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.google.gson.Gson;

@WebServlet("/api/logout")
public class LogoutServlet extends HttpServlet {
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
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setHeader("Access-Control-Max-Age", "3600"); // Cache preflight 1 hour
    }

    // LOGOUT METHOD - updated call
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(request, response); // Updated call
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        Map<String, Object> resMap = new HashMap<>();
        // Get existing session
        HttpSession session = request.getSession(false);
        if (session != null) {
            String userName = (String) session.getAttribute("userName");
            // Destroy session
            session.invalidate();
            System.out.println("DEBUG: Session destroyed for user: " + userName);
            resMap.put("status", "success");
            resMap.put("message", "Logout successful");
        }
        else {
            resMap.put("status", "error");
            resMap.put("message", "No active session found");
        }
        String jsonResponse = new Gson().toJson(resMap);
        response.getWriter().write(jsonResponse);
    }

    // PREFLIGHT SUPPORT - updated call
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}