package com.expensetracker.servlet;

import com.expensetracker.dao.ExpenseDao;
import com.expensetracker.model.Expense;
import com.expensetracker.model.ExpenseSummary;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebServlet("/expenses")
public class ExpenseServlet extends HttpServlet {
    private final ExpenseDao expenseDao = new ExpenseDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!ensureLoggedIn(request, response)) {
            return;
        }

        try {
            HttpSession session = request.getSession(false);
            long userId = (long) session.getAttribute("userId");
            
            List<Expense> expenses = expenseDao.findByUserId(userId);
            ExpenseSummary summary = expenseDao.getSummaryByUserId(userId);
            populateUserDetails(request);
            request.setAttribute("expenses", expenses);
            request.setAttribute("summary", summary);
            forwardToPage(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to load expenses", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!ensureLoggedIn(request, response)) {
            return;
        }

        String action = valueOrEmpty(request.getParameter("action")).toLowerCase();
        try {
            if ("delete".equals(action)) {
                handleDelete(request, response);
                return;
            }

            handleCreate(request, response);
        } catch (SQLException ex) {
            throw new ServletException("Unable to update expense data", ex);
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        HttpSession session = request.getSession(false);
        long userId = (long) session.getAttribute("userId");
        
        String dateValue = valueOrEmpty(request.getParameter("expenseDate"));
        String category = valueOrEmpty(request.getParameter("category"));
        String description = valueOrEmpty(request.getParameter("description"));
        String amountValue = valueOrEmpty(request.getParameter("amount"));

        String dateError = validateDate(dateValue);
        String categoryError = validateCategory(category);
        String amountError = validateAmount(amountValue);

        if (dateError != null || categoryError != null || amountError != null) {
            response.sendRedirect(request.getContextPath() + "/expenses?error=" + 
                (dateError != null ? dateError : (categoryError != null ? categoryError : amountError)));
            return;
        }

        LocalDate expenseDate;
        BigDecimal amount;
        try {
            expenseDate = LocalDate.parse(dateValue);
            amount = new BigDecimal(amountValue).setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (DateTimeParseException | NumberFormatException ex) {
            response.sendRedirect(request.getContextPath() + "/expenses?error=Invalid%20date%20or%20amount");
            return;
        }

        if (amount.signum() <= 0) {
            response.sendRedirect(request.getContextPath() + "/expenses?error=Amount%20must%20be%20positive");
            return;
        }

        Expense expense = new Expense(userId, expenseDate, category, description, amount);
        expenseDao.create(expense);

        response.sendRedirect(request.getContextPath() + "/expenses?message=Expense%20added%20successfully");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        String idValue = valueOrEmpty(request.getParameter("id"));
        if (!idValue.isBlank()) {
            try {
                expenseDao.delete(Long.parseLong(idValue));
            } catch (NumberFormatException ignored) {
                // Invalid ids are ignored and the user is returned to the list page.
            }
        }
        response.sendRedirect(request.getContextPath() + "/expenses?message=Expense%20deleted");
    }

    private void forwardToPage(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/expenses.jsp");
        dispatcher.forward(request, response);
    }

    private boolean ensureLoggedIn(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        return true;
    }

    private void populateUserDetails(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("userName", session.getAttribute("userName"));
            request.setAttribute("userEmail", session.getAttribute("userEmail"));
        }
    }

    private String validateDate(String date) {
        if (date.isBlank()) {
            return "Date%20is%20required";
        }
        return null;
    }

    private String validateCategory(String category) {
        if (category.isBlank()) {
            return "Category%20is%20required";
        }
        return null;
    }

    private String validateAmount(String amount) {
        if (amount.isBlank()) {
            return "Amount%20is%20required";
        }
        return null;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
