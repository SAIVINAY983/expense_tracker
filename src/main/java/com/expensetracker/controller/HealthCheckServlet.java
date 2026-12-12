package com.expensetracker.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Simple health-check servlet used in Phase 1 to verify that
 * Java Servlets and Apache Tomcat 10.1 are configured properly.
 */
@WebServlet("/health")
public class HealthCheckServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.printf(
                "{\"status\":\"UP\",\"app\":\"Personal Expense Tracker\",\"javaVersion\":\"%s\",\"serverInfo\":\"%s\"}",
                System.getProperty("java.version"),
                getServletContext().getServerInfo().replace("\"", "\\\"")
            );
        }
    }
}
