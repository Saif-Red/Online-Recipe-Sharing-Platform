package com.recipehub.controller;

import com.recipehub.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Shared controller helpers for authenticated users, flash messages,
 * and safe handling of unexpected server errors.
 */
public abstract class BaseServlet extends HttpServlet {

    protected User currentUser(HttpServletRequest request) {
        if (request.getSession(false) == null) {
            return null;
        }
        return (User) request.getSession(false).getAttribute("loggedInUser");
    }

    protected void setFlash(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashMessage", message);
    }

    /**
     * Logs technical details on the server without exposing them to users.
     */
    protected void logServerError(String operation, Throwable error) {
        Logger.getLogger(getClass().getName()).log(Level.SEVERE, operation, error);
    }

    /**
     * Logs an unexpected failure and forwards to the generic application error page.
     */
    protected void showServerError(
            HttpServletRequest request,
            HttpServletResponse response,
            String operation,
            Throwable error,
            String userMessage
    ) throws ServletException, IOException {

        logServerError(operation, error);

        if (response.isCommitted()) {
            throw new ServletException(operation, error);
        }

        response.resetBuffer();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute("errorCode", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute("errorMessage", userMessage);
        request.getRequestDispatcher("/WEB-INF/views/error.jsp")
                .forward(request, response);
    }
}
