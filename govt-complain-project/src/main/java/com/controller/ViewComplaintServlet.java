package com.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.dto.ComplaintDTO;
import com.google.gson.Gson;
import com.service.ComplaintService;

@WebServlet("/api/viewComplaints")
public class ViewComplaintServlet extends HttpServlet {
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
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
        response.setHeader("Access-Control-Max-Age", "3600"); // Cache preflight 1 hour
    }

    // VIEW COMPLAINT METHOD - updated call
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        setCorsHeaders(request, response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        Map<String, Object> res = new HashMap<>();
        // CHECK SESSION
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            res.put("status", "error");
            res.put("message", "Please login first");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new Gson().toJson(res));
            return;
        }
        int userId = (int) session.getAttribute("userId");
        ComplaintService service = new ComplaintService();
        String complaintNumber = request.getParameter("complaintNumber");
        List<ComplaintDTO> complaints = new ArrayList<>();
        // =====================================
        // GET SINGLE COMPLAINT
        // =====================================
        if (complaintNumber != null && !complaintNumber.isEmpty()) {
            ComplaintDTO complaint =
                    service.getComplaintByNumber(complaintNumber);
            if (complaint != null && complaint.getUserId() == userId) {
                complaints.add(complaint);
                res.put("status", "success");
                res.put("count", complaints.size());
                res.put("complaints", complaints);
            }
            else {
                res.put("status", "error");
                res.put("message", "Complaint not found");
            }
        }
        // =====================================
        // GET ALL COMPLAINTS
        // =====================================
        else {
            complaints =
                    service.getComplaintsByUserId(userId);
            res.put("status", "success");
            res.put("count", complaints.size()); 
            res.put("complaints", complaints);
        }
        response.getWriter().write(new Gson().toJson(res));
    }

    // PREFLIGHT SUPPORT - updated call
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) throws IOException {
        setCorsHeaders(request, response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
}