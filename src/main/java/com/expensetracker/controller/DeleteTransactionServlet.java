package com.expensetracker.controller;

import com.expensetracker.service.TransactionService;
import com.expensetracker.service.TransactionService.TransactionResult;
import com.expensetracker.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles secure POST-only deletion of a transaction owned by the logged-in user.
 */
@WebServlet("/transactions/delete")
public class DeleteTransactionServlet extends HttpServlet {

    private final TransactionService transactionService = new TransactionService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        if (!CsrfUtil.isValid(req)) {
            session.setAttribute("flashError", "Invalid or expired request. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        int txId = parseId(req.getParameter("id"));

        TransactionResult result = transactionService.deleteTransaction(userId, txId);
        if (result.isSuccess()) {
            session.setAttribute("flashSuccess", "Transaction #" + txId + " deleted successfully.");
        } else {
            session.setAttribute("flashError", result.getErrorMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/transactions");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/transactions");
    }

    private int parseId(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
