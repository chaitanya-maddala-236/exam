<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Expense Tracker - Home</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Expense Tracker</h1>
            <p>Manage your expenses efficiently</p>
        </div>

        <div class="home-content">
            <div class="welcome-section">
                <h2>Welcome to Expense Tracker</h2>
                <p>Track, manage, and analyze your daily expenses with ease.</p>
            </div>

            <div class="auth-buttons">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Login</a>
                <a href="${pageContext.request.contextPath}/register" class="btn btn-secondary">Register</a>
            </div>

            <div class="features">
                <h3>Features:</h3>
                <ul>
                    <li>✓ User Authentication</li>
                    <li>✓ Add & View Expenses</li>
                    <li>✓ Expense Summary</li>
                    <li>✓ Secure Session Management</li>
                </ul>
            </div>
        </div>
    </div>
</body>
</html>
