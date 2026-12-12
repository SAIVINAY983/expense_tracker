package com.expensetracker.controller;

import com.expensetracker.model.Category;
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
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Handles displaying and submitting the Add Transaction form (INCOME / EXPENSE).
 */
@WebServlet("/add-transaction")
public class AddTransactionServlet extends HttpServlet {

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
        CsrfUtil.getOrCreateToken(req);

        String requestedType = req.getParameter("type");
        String defaultType = "INCOME".equalsIgnoreCase(requestedType) ? "INCOME" : "EXPENSE";

        req.setAttribute("transactionType", defaultType);
        req.setAttribute("transactionDate", LocalDate.now().toString());
        loadCategoriesAttribute(req, userId);

        req.setAttribute("activePage", "add-transaction");
        req.getRequestDispatcher("/WEB-INF/views/add-transaction.jsp").forward(req, resp);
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

        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("error", "Invalid or expired form submission. Please try again.");
            preserveFormInputs(req);
            loadCategoriesAttribute(req, userId);
            CsrfUtil.getOrCreateToken(req);
            req.setAttribute("activePage", "add-transaction");
            req.getRequestDispatcher("/WEB-INF/views/add-transaction.jsp").forward(req, resp);
            return;
        }

        String transactionType = req.getParameter("transactionType");
        String amount = req.getParameter("amount");
        String categoryId = req.getParameter("categoryId");
        String transactionDate = req.getParameter("transactionDate");
        String description = req.getParameter("description");

        TransactionResult result = transactionService.addTransaction(
            userId, transactionType, amount, categoryId, transactionDate, description
        );

        if (result.isSuccess()) {
            String typeLabel = "INCOME".equals(result.getTransaction().getTransactionType())
                ? "Income" : "Expense";
            session.setAttribute("flashSuccess", typeLabel + " transaction added successfully.");
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        req.setAttribute("error", result.getErrorMessage());
        preserveFormInputs(req);
        loadCategoriesAttribute(req, userId);
        CsrfUtil.getOrCreateToken(req);
        req.setAttribute("activePage", "add-transaction");
        req.getRequestDispatcher("/WEB-INF/views/add-transaction.jsp").forward(req, resp);
    }

    private void loadCategoriesAttribute(HttpServletRequest req, int userId) {
        try {
            List<Category> categories = transactionService.getCategoriesForUser(userId);
            req.setAttribute("categories", categories);
        } catch (SQLException e) {
            System.err.println("Error loading categories for userId=" + userId + ": " + e.getMessage());
            req.setAttribute("categories", Collections.emptyList());
            if (req.getAttribute("error") == null) {
                req.setAttribute("error", "Unable to load categories right now.");
            }
        }
    }

    private void preserveFormInputs(HttpServletRequest req) {
        String rawType = req.getParameter("transactionType");
        String safeType = (rawType != null && "INCOME".equalsIgnoreCase(rawType.trim()))
            ? "INCOME" : "EXPENSE";
        req.setAttribute("transactionType", safeType.toUpperCase(Locale.ROOT));
        req.setAttribute("amount", req.getParameter("amount"));
        req.setAttribute("selectedCategoryId", req.getParameter("categoryId"));
        req.setAttribute("transactionDate", req.getParameter("transactionDate"));
        req.setAttribute("description", req.getParameter("description"));
    }
}
