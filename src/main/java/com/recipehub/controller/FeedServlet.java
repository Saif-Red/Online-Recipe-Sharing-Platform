package com.recipehub.controller;

import com.recipehub.dao.RecipeDAO;
import com.recipehub.exception.DataAccessException;
import com.recipehub.exception.ValidationException;
import com.recipehub.model.RecipeSortOption;
import com.recipehub.service.RecipeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/feed")
public class FeedServlet extends BaseServlet {
    private final RecipeService recipeService = new RecipeService(new RecipeDAO());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String search = request.getParameter("q");
        String cuisine = request.getParameter("cuisine");
        String difficulty = request.getParameter("difficulty");
        String maxTimeValue = request.getParameter("maxTime");
        String sort = request.getParameter("sort");

        Integer maxTime = null;
        String error = null;

        if (maxTimeValue != null && !maxTimeValue.isBlank()) {
            try {
                maxTime = Integer.parseInt(maxTimeValue);
                if (maxTime < 1 || maxTime > 240) {
                    maxTime = null;
                    error = "Please choose a valid maximum cooking time.";
                }
            } catch (NumberFormatException e) {
                error = "Please choose a valid maximum cooking time.";
            }
        }

        if (difficulty != null && !difficulty.isBlank()
                && !difficulty.equals("EASY")
                && !difficulty.equals("MEDIUM")
                && !difficulty.equals("HARD")) {
            difficulty = "";
            error = "Please choose a valid difficulty.";
        }

        if (sort != null && !sort.isBlank()) {
            try {
                RecipeSortOption.fromParameter(sort);
            } catch (IllegalArgumentException e) {
                sort = RecipeSortOption.NEWEST.name();
                error = "Please choose a valid sorting option.";
            }
        }

        try {
            request.setAttribute(
                    "recipes",
                    recipeService.getFeed(search, cuisine, difficulty, maxTime, sort)
            );
            request.setAttribute("selectedDifficulty", difficulty == null ? "" : difficulty);
            request.setAttribute("selectedMaxTime", maxTime == null ? "" : maxTime.toString());
            request.setAttribute(
                    "selectedSort",
                    RecipeSortOption.fromParameter(sort).name()
            );

            if (error != null) {
                request.setAttribute("error", error);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }

            request.getRequestDispatcher("/WEB-INF/views/feed.jsp").forward(request, response);

        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            request.setAttribute("recipes", java.util.Collections.emptyList());
            request.getRequestDispatcher("/WEB-INF/views/feed.jsp").forward(request, response);

        } catch (DataAccessException e) {
            showServerError(
                    request,
                    response,
                    "Could not load the recipe feed.",
                    e,
                    "The recipe feed is temporarily unavailable. Please try again."
            );
        }
    }
}
