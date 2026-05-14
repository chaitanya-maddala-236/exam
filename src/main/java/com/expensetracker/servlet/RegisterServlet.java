package com.expensetracker.servlet;

import com.expensetracker.dao.UserDao;
import com.expensetracker.model.User;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$|^\\+\\d{1,3}\\d{9,12}$");
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/register.jsp");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String name = valueOrEmpty(request.getParameter("name"));
        String email = valueOrEmpty(request.getParameter("email")).toLowerCase();
        String phone = valueOrEmpty(request.getParameter("phone"));
        String password = valueOrEmpty(request.getParameter("password"));
        String confirmPassword = valueOrEmpty(request.getParameter("confirmPassword"));

        request.setAttribute("nameValue", name);
        request.setAttribute("emailValue", email);
        request.setAttribute("phoneValue", phone);

        String nameError = validateName(name);
        String emailError = validateEmail(email);
        String phoneError = validatePhone(phone);
        String passwordError = validatePassword(password);
        String confirmPasswordError = validateConfirmPassword(password, confirmPassword);

        if (nameError != null || emailError != null || phoneError != null || passwordError != null || confirmPasswordError != null) {
            request.setAttribute("nameError", nameError);
            request.setAttribute("emailError", emailError);
            request.setAttribute("phoneError", phoneError);
            request.setAttribute("passwordError", passwordError);
            request.setAttribute("confirmPasswordError", confirmPasswordError);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/register.jsp");
            dispatcher.forward(request, response);
            return;
        }

        try {
            // Check if email already exists
            User existingUser = userDao.findByEmail(email);
            if (existingUser != null) {
                request.setAttribute("nameValue", name);
                request.setAttribute("emailValue", email);
                request.setAttribute("phoneValue", phone);
                request.setAttribute("emailError", "Email already registered. Please use another email or login.");
                RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/register.jsp");
                dispatcher.forward(request, response);
                return;
            }

            User user = new User(name, email, phone, password);
            userDao.register(user);

            // Redirect to login with success message
            response.sendRedirect(request.getContextPath() + "/login?message=Registration%20successful.%20Please%20login.");
        } catch (SQLException ex) {
            throw new ServletException("Database error during registration", ex);
        }
    }

    private String validateName(String name) {
        if (name.isBlank()) {
            return "Please enter your name.";
        }

        if (name.length() < 2) {
            return "Name must be at least 2 characters long.";
        }

        if (name.length() > 80) {
            return "Name must be 80 characters or fewer.";
        }

        return null;
    }

    private String validateEmail(String email) {
        if (email.isBlank()) {
            return "Please enter your email address.";
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "Please enter a valid email address.";
        }

        return null;
    }

    private String validatePhone(String phone) {
        if (phone.isBlank()) {
            return "Please enter your phone number.";
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            return "Please enter a valid phone number (10 digits or international format).";
        }

        return null;
    }

    private String validatePassword(String password) {
        if (password.isBlank()) {
            return "Please enter your password.";
        }

        if (password.length() < 4) {
            return "Password must be at least 4 characters long.";
        }

        if (password.length() > 50) {
            return "Password must be 50 characters or fewer.";
        }

        return null;
    }

    private String validateConfirmPassword(String password, String confirmPassword) {
        if (confirmPassword.isBlank()) {
            return "Please confirm your password.";
        }

        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }

        return null;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
