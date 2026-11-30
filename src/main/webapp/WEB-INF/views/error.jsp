<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.recipehub.util.HtmlUtil" %>
<%
    Object statusValue = request.getAttribute("errorCode");
    if (statusValue == null) {
        statusValue = request.getAttribute("jakarta.servlet.error.status_code");
    }

    int statusCode = 500;
    if (statusValue != null) {
        try {
            statusCode = Integer.parseInt(statusValue.toString());
        } catch (NumberFormatException ignored) {
            statusCode = 500;
        }
    }

    String message = (String) request.getAttribute("errorMessage");
    if (message == null || message.isBlank()) {
        if (statusCode == 404) {
            message = "The page you requested could not be found.";
        } else if (statusCode == 403) {
            message = "You do not have permission to access this page.";
        } else if (statusCode == 400) {
            message = "The request could not be understood.";
        } else {
            message = "Something went wrong while processing your request. Please try again.";
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error <%= statusCode %> | RecipeHub</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <style>
        .error-page { min-height: 70vh; display: grid; place-items: center; padding: 32px 16px; }
        .error-card { width: min(100%, 520px); padding: 36px; border-radius: 20px; background: #fff; box-shadow: 0 12px 40px rgba(0,0,0,.08); text-align: center; }
        .error-code { display: inline-block; margin-bottom: 12px; padding: 7px 13px; border-radius: 999px; background: #f5eee7; color: #8a5638; font-weight: 800; }
        .error-card h1 { margin: 8px 0 12px; }
        .error-card p { line-height: 1.6; }
        .error-actions { display: flex; justify-content: center; gap: 12px; flex-wrap: wrap; margin-top: 24px; }
    </style>
</head>
<body>
<main class="error-page">
    <section class="error-card" role="alert">
        <span class="error-code">Error <%= statusCode %></span>
        <h1>We couldn't complete that request</h1>
        <p><%= HtmlUtil.escapeHtml(message) %></p>
        <div class="error-actions">
            <a class="btn primary" href="<%= request.getContextPath() %>/feed">Return to RecipeHub</a>
            <a class="btn" href="<%= request.getContextPath() %>/login.jsp">Sign in</a>
        </div>
    </section>
</main>
</body>
</html>
