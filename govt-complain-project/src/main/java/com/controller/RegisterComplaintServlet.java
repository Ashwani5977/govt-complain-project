package com.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.dto.ComplaintDTO;
import com.google.gson.Gson;
import com.service.ComplaintService;

@WebServlet("/api/complaints")
public class RegisterComplaintServlet extends HttpServlet {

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

    // REGISTER COMPLAINT - updated call
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        setCorsHeaders(request, response); // Updated call
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        Map<String, Object> res = new HashMap<>();
        // CHECK SESSION
        HttpSession session = request.getSession(false);
        if (session == null) {
            res.put("status", "error");
            res.put("message", "Please login first");
            response.getWriter().write(new Gson().toJson(res));
            return;
        }
        // GET userId and userName from session
        Integer userId = (Integer) session.getAttribute("userId");
        String userName = (String) session.getAttribute("userName");
        if (userId == null) {
            res.put("status", "error");
            res.put("message", "Session expired. Please login again");
            response.getWriter().write(new Gson().toJson(res));
            return;
        }
        // READ JSON
        StringBuilder json = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            json.append(line);
        }
        ComplaintDTO complaint =
                new Gson().fromJson(json.toString(), ComplaintDTO.class);
        // SET SESSION DATA
        complaint.setUserId(userId);
        complaint.setUsername(userName);
        // CALL SERVICE
        ComplaintService service = new ComplaintService();
        boolean isRegistered =
                service.registerComplaint(complaint);
        if (isRegistered) {
            res.put("status", "success");
            res.put("message", "Complaint registered successfully");
        }
        else {
            res.put("status", "error");
            res.put("message", "Failed to register complaint");
        }
        response.getWriter().write(new Gson().toJson(res));
    }

    // PREFLIGHT SUPPORT - updated call
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        setCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}