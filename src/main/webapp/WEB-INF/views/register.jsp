<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.expensetracker.util.HtmlUtils" %>
<%
    String nameValue = (String) request.getAttribute("nameValue");
    String emailValue = (String) request.getAttribute("emailValue");
    String phoneValue = (String) request.getAttribute("phoneValue");
    String nameError = (String) request.getAttribute("nameError");
    String emailError = (String) request.getAttribute("emailError");
    String phoneError = (String) request.getAttribute("phoneError");
    String passwordError = (String) request.getAttribute("passwordError");
    String confirmPasswordError = (String) request.getAttribute("confirmPasswordError");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - Expense Tracker</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body class="auth-page">
<div class="auth-container">
    <div class="auth-box">
        <h1>Expense Tracker - Register</h1>

        <form method="post" action="<%= request.getContextPath() %>/register" id="registerForm" novalidate>
            <div class="form-group">
                <label for="name">Full Name:</label>
                <input type="text" id="name" name="name" value="<%= nameValue != null ? HtmlUtils.escape(nameValue) : "" %>" placeholder="Enter your full name" maxlength="80" required>
                <% if (nameError != null && !nameError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(nameError) %></span>
                <% } %>
            </div>

            <div class="form-group">
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" value="<%= emailValue != null ? HtmlUtils.escape(emailValue) : "" %>" placeholder="Enter your email" required>
                <% if (emailError != null && !emailError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(emailError) %></span>
                <% } %>
            </div>

            <div class="form-group">
                <label for="phone">Phone Number:</label>
                <input type="text" id="phone" name="phone" value="<%= phoneValue != null ? HtmlUtils.escape(phoneValue) : "" %>" placeholder="Enter your phone number (10 digits)" required>
                <% if (phoneError != null && !phoneError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(phoneError) %></span>
                <% } %>
            </div>

            <div class="form-group">
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" placeholder="Enter a password (min 4 characters)" required>
                <% if (passwordError != null && !passwordError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(passwordError) %></span>
                <% } %>
            </div>

            <div class="form-group">
                <label for="confirmPassword">Confirm Password:</label>
                <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Confirm your password" required>
                <% if (confirmPasswordError != null && !confirmPasswordError.isBlank()) { %>
                <span class="error-text"><%= HtmlUtils.escape(confirmPasswordError) %></span>
                <% } %>
            </div>

            <button type="submit" class="btn btn-primary">Register</button>
        </form>

        <p class="auth-link">Already have an account? <a href="<%= request.getContextPath() %>/login">Login here</a></p>
        <p class="auth-link"><a href="<%= request.getContextPath() %>/">Back to Home</a></p>
    </div>
</div>

<script src="<%= request.getContextPath() %>/assets/js/app.js"></script>
<script>
    function validateRegisterForm() {
        let name = document.getElementById('name').value.trim();
        let email = document.getElementById('email').value.trim();
        let phone = document.getElementById('phone').value.trim();
        let password = document.getElementById('password').value.trim();
        let confirmPassword = document.getElementById('confirmPassword').value.trim();
        let isValid = true;

        // Name validation
        if (!name) {
            alert('Name is required');
            isValid = false;
        } else if (name.length < 2) {
            alert('Name must be at least 2 characters');
            isValid = false;
        } else if (name.length > 80) {
            alert('Name must be 80 characters or less');
            isValid = false;
        }

        // Email validation
        if (!email) {
            alert('Email is required');
            isValid = false;
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            alert('Please enter a valid email address');
            isValid = false;
        }

        // Phone validation
        if (!phone) {
            alert('Phone number is required');
            isValid = false;
        } else if (!/^\d{10}$|^\+\d{1,3}\d{9,12}$/.test(phone)) {
            alert('Please enter a valid phone number (10 digits or international format)');
            isValid = false;
        }

        // Password validation
        if (!password) {
            alert('Password is required');
            isValid = false;
        } else if (password.length < 4) {
            alert('Password must be at least 4 characters');
            isValid = false;
        } else if (password.length > 50) {
            alert('Password must be 50 characters or less');
            isValid = false;
        }

        // Confirm password validation
        if (!confirmPassword) {
            alert('Please confirm your password');
            isValid = false;
        } else if (password !== confirmPassword) {
            alert('Passwords do not match');
            isValid = false;
        }

        return isValid;
    }

    document.getElementById('registerForm').addEventListener('submit', function(e) {
        if (!validateRegisterForm()) {
            e.preventDefault();
        }
    });
</script>
</body>
</html>
