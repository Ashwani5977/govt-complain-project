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

@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	// CORS HEADERS
	private void setCorsHeaders(HttpServletRequest request, HttpServletResponse response) {

		String origin = request.getHeader("Origin");

		String allowedOrigin = "https://govt-project-kpaw.onrender.com";

		if (origin != null && (origin.equals(allowedOrigin) || origin.equals("http://localhost:3000"))) {

			response.setHeader("Access-Control-Allow-Origin", origin);
		}

		response.setHeader("Access-Control-Allow-Credentials", "true");

		response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");

		response.setHeader("Access-Control-Allow-Headers", "Content-Type");

		response.setHeader("Access-Control-Max-Age", "3600");
	}

	// LOGIN
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		setCorsHeaders(request, response);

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
		if (user.getUserName() == null || user.getUserName().isEmpty() || user.getPassword() == null
				|| user.getPassword().isEmpty()) {

			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

			response.getWriter().write(

					"{\"status\":\"error\",\"message\":\"Username and password required\"}");

			return;
		}

		UserService service = new UserService();

		UserDTO loggedInUser = service.loginUser(user.getUserName(), user.getPassword());

		if (loggedInUser != null) {

			// CREATE SESSION
			HttpSession session = request.getSession(true);

			session.setAttribute("loggedInUser", loggedInUser);

			session.setAttribute("userId", loggedInUser.getUserId());

			session.setAttribute("userName", loggedInUser.getUserName());

			session.setAttribute("name", loggedInUser.getName());

			session.setMaxInactiveInterval(30 * 60);

			// IMPORTANT COOKIE FIX FOR RENDER

			Cookie cookie = new Cookie("JSESSIONID", session.getId());

			cookie.setHttpOnly(true);

			cookie.setSecure(true);

			cookie.setPath("/");

			cookie.setMaxAge(30 * 60);

			cookie.setAttribute("SameSite", "None");

			response.addCookie(cookie);

			System.out.println("SESSION CREATED: " + session.getId());

			Map<String, Object> map = new HashMap<>();

			map.put("status", "success");

			map.put("message", "Login successful");

			map.put("userId", loggedInUser.getUserId());

			map.put("userName", loggedInUser.getUserName());

			map.put("name", loggedInUser.getName());

			String res = new Gson().toJson(map);

			response.setStatus(HttpServletResponse.SC_OK);

			response.getWriter().write(res);

		}

		else {

			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

			response.getWriter().write(

					"{\"status\":\"error\",\"message\":\"Invalid username or password\"}");

		}

	}

	// PREFLIGHT
	@Override
	protected void doOptions(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		setCorsHeaders(request, response);

		response.setStatus(HttpServletResponse.SC_OK);

	}

}