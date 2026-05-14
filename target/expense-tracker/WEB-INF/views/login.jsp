<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.expensetracker.util.HtmlUtils" %>
<%
    String emailValue = (String) request.getAttribute("emailValue");
    String emailError = (String) request.getAttribute("emailError");
    String passwordError = (String) request.getAttribute("passwordError");
    String loginError = (String) request.getAttribute("loginError");
    String message = request.getParameter("message");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Expense Tracker</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body class="auth-page">
<div class="auth-container">
    <div class="auth-box">
        <h1>Expense Tracker - Login</h1>
        
        <% if (message != null && !message.isBlank()) { %>
        <div class="alert alert-success"><%= HtmlUtils.escape(message) %></div>
        <% } %>
        
        <% if (loginError != null && !loginError.isBlank()) { %>
        <div class="alert alert-error"><%= HtmlUtils.escape(loginError) %></div>
        <% } %>

        <form method="post" action="<%= request.getContextPath() %>/login" id="loginForm" novalidate>
            <div class="form-group">
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" value="<%= emailValue != null ? HtmlUtils.escape(emailValue) : "" %>" placeholder="Enter your email" required>
                <% if (emailError != null && !emailError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(emailError) %></span>
                <% } %>
            </div>

            <div class="form-group">
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" placeholder="Enter your password" required>
                <% if (passwordError != null && !passwordError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(passwordError) %></span>
                <% } %>
            </div>

            <button type="submit" class="btn btn-primary">Login</button>
        </form>

        <p class="auth-link">Don't have an account? <a href="<%= request.getContextPath() %>/register">Register here</a></p>
        <p class="auth-link"><a href="<%= request.getContextPath() %>/">Back to Home</a></p>
    </div>
</div>

<script src="<%= request.getContextPath() %>/assets/js/app.js"></script>
<script>
    function validateLoginForm() {
        let email = document.getElementById('email').value.trim();
        let password = document.getElementById('password').value.trim();
        let isValid = true;

        // Clear previous errors
        document.querySelectorAll('.error-text').forEach(el => el.style.display = 'none');

        // Email validation
        if (!email) {
            alert('Email is required');
            isValid = false;
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            alert('Please enter a valid email address');
            isValid = false;
        }

        // Password validation
        if (!password) {
            alert('Password is required');
            isValid = false;
        } else if (password.length < 4) {
            alert('Password must be at least 4 characters');
            isValid = false;
        }

        return isValid;
    }

    document.getElementById('loginForm').addEventListener('submit', function(e) {
        if (!validateLoginForm()) {
            e.preventDefault();
        }
    });
</script>
</body>
</html>