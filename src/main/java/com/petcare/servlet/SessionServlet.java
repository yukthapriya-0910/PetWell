package com.petcare.servlet;

import java.io.IOException;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class SessionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute("user");
        Object role = session == null ? null : session.getAttribute("role");
        boolean authenticated = user != null;
        PortalJson.write(response, "{\"authenticated\":" + authenticated
                + ",\"role\":" + PortalJson.value(role == null ? "user" : role.toString()) + "}");
    }
}
