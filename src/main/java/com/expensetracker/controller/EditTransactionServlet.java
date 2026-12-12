package com.expensetracker.controller;

import com.expensetracker.model.Category;
import com.expensetracker.model.Transaction;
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
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Handles loading and updating an existing transaction owned by the logged-in user.
 */
@WebServlet("/transactions/edit")
public class EditTransactionServlet extends HttpServlet {

    private final TransactionService transactionService = new TransactionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        int txId = parseId(req.getParameter("id"));
        if (txId <= 0) {
            session.setAttribute("flashError", "Invalid transaction ID.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
            return;
        }

        try {
            Optional<Transaction> txOpt = transactionService.getTransactionForUser(txId, userId);
            if (txOpt.isEmpty()) {
                session.setAttribute("flashError", "Transaction not found or access denied.");
                resp.sendRedirect(req.getContextPath() + "/transactions");
                return;
            }

            Transaction tx = txOpt.get();
            populateEditViewAttributes(req, userId, tx,
                tx.getAmount().toPlainString(),
                String.valueOf(tx.getCategoryId()),
                tx.getTransactionDate().toString(),
                tx.getDescription() != null ? tx.getDescription() : ""
            );
            CsrfUtil.getOrCreateToken(req);
            req.setAttribute("activePage", "transactions");
            req.getRequestDispatcher("/WEB-INF/views/edit-transaction.jsp").forward(req, resp);
        } catch (SQLException e) {
            System.err.println("Error loading transaction for edit id=" + txId + ": " + e.getMessage());
            session.setAttribute("flashError", "Unable to load transaction right now.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");
        int txId = parseId(req.getParameter("id"));

        if (!CsrfUtil.isValid(req)) {
            session.setAttribute("flashError", "Invalid or expired form submission. Please try again.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
            return;
        }

        if (txId <= 0) {
            session.setAttribute("flashError", "Invalid transaction ID.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
            return;
        }

        String amount = req.getParameter("amount");
        String categoryId = req.getParameter("categoryId");
        String transactionDate = req.getParameter("transactionDate");
        String description = req.getParameter("description");

        TransactionResult result = transactionService.updateTransaction(
            userId, txId, amount, categoryId, transactionDate, description
        );

        if (result.isSuccess()) {
            session.setAttribute("flashSuccess", "Transaction #" + txId + " updated successfully.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
            return;
        }

        // Reload owned transaction for form redisplay; if unauthorized/missing, redirect safely
        try {
            Optional<Transaction> txOpt = transactionService.getTransactionForUser(txId, userId);
            if (txOpt.isEmpty()) {
                session.setAttribute("flashError", "Transaction not found or access denied.");
                resp.sendRedirect(req.getContextPath() + "/transactions");
                return;
            }

            req.setAttribute("error", result.getErrorMessage());
            populateEditViewAttributes(req, userId, txOpt.get(), amount, categoryId, transactionDate, description);
            CsrfUtil.getOrCreateToken(req);
            req.setAttribute("activePage", "transactions");
            req.getRequestDispatcher("/WEB-INF/views/edit-transaction.jsp").forward(req, resp);
        } catch (SQLException e) {
            System.err.println("Error reloading transaction id=" + txId + ": " + e.getMessage());
            session.setAttribute("flashError", "Unable to update transaction right now.");
            resp.sendRedirect(req.getContextPath() + "/transactions");
        }
    }

    private void populateEditViewAttributes(
            HttpServletRequest req,
            int userId,
            Transaction tx,
            String amount,
            String categoryId,
            String transactionDate,
            String description) throws SQLException {

        List<Category> allCategories = transactionService.getCategoriesForUser(userId);
        List<Category> matchingCategories = allCategories.stream()
            .filter(c -> tx.getTransactionType().equals(c.getTransactionType()))
            .toList();

        req.setAttribute("transaction", tx);
        req.setAttribute("categories", matchingCategories != null ? matchingCategories : Collections.emptyList());
        req.setAttribute("amount", amount);
        req.setAttribute("selectedCategoryId", categoryId);
        req.setAttribute("transactionDate", transactionDate);
        req.setAttribute("description", description);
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
