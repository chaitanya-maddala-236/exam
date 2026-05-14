package com.expensetracker.servlet;

import com.expensetracker.dao.UserDao;
import com.expensetracker.model.User;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            response.sendRedirect(request.getContextPath() + "/expenses");
            return;
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/login.jsp");
        dispatcher.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = valueOrEmpty(request.getParameter("email")).toLowerCase();
        String password = valueOrEmpty(request.getParameter("password"));

        request.setAttribute("emailValue", email);

        String emailError = validateEmail(email);
        String passwordError = validatePassword(password);

        if (emailError != null || passwordError != null) {
            request.setAttribute("emailError", emailError);
            request.setAttribute("passwordError", passwordError);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/login.jsp");
            dispatcher.forward(request, response);
            return;
        }

        try {
            User user = userDao.login(email, password);
            if (user != null) {
                HttpSession session = request.getSession(true);
                session.setAttribute("userId", user.getId());
                session.setAttribute("userName", user.getName());
                session.setAttribute("userEmail", user.getEmail());
                response.sendRedirect(request.getContextPath() + "/expenses?message=Welcome,%20" + user.getName());
            } else {
                request.setAttribute("emailValue", email);
                request.setAttribute("loginError", "Invalid email or password");
                RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/login.jsp");
                dispatcher.forward(request, response);
            }
        } catch (SQLException ex) {
            throw new ServletException("Database error during login", ex);
        }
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

    private String validatePassword(String password) {
        if (password.isBlank()) {
            return "Please enter your password.";
        }

        if (password.length() < 4) {
            return "Password must be at least 4 characters long.";
        }

        return null;
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}