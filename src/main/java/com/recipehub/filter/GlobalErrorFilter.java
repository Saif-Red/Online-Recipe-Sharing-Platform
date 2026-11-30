package com.recipehub.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Provides a final safety net for unexpected application exceptions.
 * Technical details are logged on the server; visitors receive a generic page.
 */
@WebFilter(urlPatterns = "/*")
public class GlobalErrorFilter implements Filter {

    private static final Logger LOGGER =
            Logger.getLogger(GlobalErrorFilter.class.getName());

    @Override
    public void init(FilterConfig filterConfig) {
        // No initialization required.
    }

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        try {
            chain.doFilter(request, response);
        } catch (ServletException e) {
            handleUnexpectedError(request, response, e);
        } catch (RuntimeException e) {
            handleUnexpectedError(request, response, e);
        }
    }

    private void handleUnexpectedError(
            HttpServletRequest request,
            HttpServletResponse response,
            Exception error
    ) throws IOException, ServletException {

        LOGGER.log(
                Level.SEVERE,
                "Unhandled request failure: " + request.getMethod()
                        + " " + request.getRequestURI(),
                error
        );

        if (response.isCommitted()) {
            throw new ServletException("The response was already committed.", error);
        }

        response.resetBuffer();
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute("errorCode", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute(
                "errorMessage",
                "Something went wrong while processing your request. Please try again."
        );
        request.getRequestDispatcher("/WEB-INF/views/error.jsp")
                .forward(request, response);
    }

    @Override
    public void destroy() {
        // No resources to release.
    }
}
