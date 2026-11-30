package com.recipehub.controller;

import com.recipehub.dao.UserDAO;
import com.recipehub.model.User;
import com.recipehub.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private static final Logger LOGGER =
            Logger.getLogger(LoginServlet.class.getName());

    private final AuthService authService = new AuthService(new UserDAO());

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        Optional<User> user;
        try {
            user = authService.login(email, password);
        } catch (RuntimeException e) {
            // Log the technical exception on the server, not in the browser.
            LOGGER.log(Level.SEVERE, "An unexpected error occurred during login.", e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute(
                    "error",
                    "Sign-in is temporarily unavailable. Please try again."
            );
            request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                    .forward(request, response);
            return;
        }

        if (user.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            request.setAttribute("error", "Invalid email or password.");
            request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                    .forward(request, response);
            return;
        }

        // Create a session if needed, then rotate its ID to prevent session fixation.
        request.getSession(true);
        request.changeSessionId();
        request.getSession(false).setAttribute("loggedInUser", user.get());

        response.sendRedirect(request.getContextPath() + "/feed");
    }
}
