package com.expensetracker.controller;

import com.expensetracker.model.Category;
import com.expensetracker.service.TransactionService;
import com.expensetracker.service.TransactionService.TransactionPage;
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

/**
 * Displays paginated, searchable, and filterable transaction history
 * for the authenticated user.
 */
@WebServlet("/transactions")
public class TransactionHistoryServlet extends HttpServlet {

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

        consumeFlash(session, req, "flashSuccess");
        consumeFlash(session, req, "flashError");

        String search = req.getParameter("search");
        String type = req.getParameter("type");
        String categoryId = req.getParameter("categoryId");
        String fromDate = req.getParameter("fromDate");
        String toDate = req.getParameter("toDate");
        String sort = req.getParameter("sort");
        String page = req.getParameter("page");

        TransactionPage txPage = transactionService.getTransactionHistory(
            userId, search, type, categoryId, fromDate, toDate, sort, page
        );

        try {
            List<Category> categories = transactionService.getCategoriesForUser(userId);
            req.setAttribute("categories", categories);
        } catch (SQLException e) {
            System.err.println("Error loading categories for history: " + e.getMessage());
            req.setAttribute("categories", Collections.emptyList());
        }

        req.setAttribute("txPage", txPage);
        req.setAttribute("search", search != null ? search.trim() : "");
        req.setAttribute("selectedType", type != null ? type.trim().toUpperCase() : "");
        req.setAttribute("selectedCategoryId", categoryId != null ? categoryId.trim() : "");
        req.setAttribute("fromDate", fromDate != null ? fromDate.trim() : "");
        req.setAttribute("toDate", toDate != null ? toDate.trim() : "");
        req.setAttribute("sort", "oldest".equalsIgnoreCase(sort) ? "oldest" : "newest");

        if (txPage.getErrorMessage() != null) {
            req.setAttribute("filterError", txPage.getErrorMessage());
        }

        req.setAttribute("activePage", "transactions");
        req.getRequestDispatcher("/WEB-INF/views/transactions.jsp").forward(req, resp);
    }

    private void consumeFlash(HttpSession session, HttpServletRequest req, String key) {
        Object val = session.getAttribute(key);
        if (val != null) {
            req.setAttribute(key, val.toString());
            session.removeAttribute(key);
        }
    }
}
