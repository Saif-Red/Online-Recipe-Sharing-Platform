<%@ page import="com.recipehub.model.Collection" %>
<%@ page import="com.recipehub.model.Recipe" %>
<%@ page import="java.util.List" %>
<%@ page import="com.recipehub.util.HtmlUtil" %>
<%@ page contentType="text/html;charset=UTF-8" %>

<%
Collection collection =
        (Collection) request.getAttribute("collection");

List<Recipe> recipes =
        (List<Recipe>) request.getAttribute("recipes");

if (recipes == null) {
    recipes = List.of();
}

String flashMessage =
        (String) session.getAttribute("flashMessage");

session.removeAttribute("flashMessage");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta
            name="viewport"
            content="width=device-width, initial-scale=1.0"
    >

    <title>
        <%= HtmlUtil.escapeHtml(collection.getName()) %> - RecipeHub
    </title>

    <link
            rel="stylesheet"
            href="${pageContext.request.contextPath}/css/style.css"
    >

</head>

<body>

<%@ include file="partials/header.jsp" %>

<main class="page-shell narrow">

    <a
            href="${pageContext.request.contextPath}/collections"
            class="back-link"
    >
        ← Back to my collections
    </a>


    <% if (flashMessage != null) { %>

        <div class="success-message">
            <%= HtmlUtil.escapeHtml(flashMessage) %>
        </div>

    <% } %>


    <section class="collection-detail-header">

        <div class="collection-detail-icon">
            ♡
        </div>

        <div>

            <p class="eyebrow">
                Your collection
            </p>

            <h1>
                <%= HtmlUtil.escapeHtml(collection.getName()) %>
            </h1>

            <% if (collection.getDescription() != null
                    && !collection.getDescription().isBlank()) { %>

                <p class="muted">
                    <%= HtmlUtil.escapeHtml(collection.getDescription()) %>
                </p>

            <% } %>

            <span class="collection-meta">
                <%= HtmlUtil.escapeHtml(recipes.size()) %>
                saved recipe<%= HtmlUtil.escapeHtml(recipes.size() == 1 ? "" : "s") %>
            </span>

        </div>

    </section>


    <% if (recipes.isEmpty()) { %>

        <section class="detail-panel empty-collection-detail">

            <div class="empty-collection-large-icon">
                ♡
            </div>

            <h2>
                No saved recipes yet
            </h2>

            <p class="muted">
                Recipes you save to this collection will appear here.
            </p>

            <a
                    href="${pageContext.request.contextPath}/feed"
                    class="btn primary"
            >
                Explore recipes
            </a>

        </section>

    <% } else { %>

        <section class="saved-recipes-grid">

            <% for (Recipe recipe : recipes) { %>

                <article class="saved-recipe-card">

                    <img
                            src="<%= HtmlUtil.escapeHtml(HtmlUtil.safeImageUrl(recipe.getImageUrl(), request.getContextPath())) %>"
                            alt="<%= HtmlUtil.escapeHtml(recipe.getTitle()) %>"
                            class="saved-recipe-image"
                    >

                    <div class="saved-recipe-content">

                        <p class="eyebrow">
                            <%= HtmlUtil.escapeHtml(recipe.getCuisine()) %>
                            ·
                            <%= HtmlUtil.escapeHtml(recipe.getDifficulty()
                                    .name()
                                    .toLowerCase()) %>
                        </p>

                        <h2>
                            <%= HtmlUtil.escapeHtml(recipe.getTitle()) %>
                        </h2>

                        <p class="saved-recipe-description">
                            <%= HtmlUtil.escapeHtml(recipe.getDescription()) %>
                        </p>

                        <div class="saved-recipe-meta">

                            <span>
                                ★
                                <%= HtmlUtil.escapeHtml(String.format(
                                        "%.1f",
                                        recipe.getAverageRating()
                                )) %>
                            </span>

                            <span>
                                <%= HtmlUtil.escapeHtml(recipe.getPrepMinutes()
                                        + recipe.getCookMinutes()) %>
                                min
                            </span>

                            <span>
                                <%= HtmlUtil.escapeHtml(recipe.getServings()) %>
                                servings
                            </span>

                        </div>

                        <div class="saved-recipe-actions">

                            <a
                                    href="${pageContext.request.contextPath}/recipe?id=<%= HtmlUtil.escapeHtml(recipe.getId()) %>"
                                    class="btn secondary"
                            >
                                View recipe
                            </a>

                            <form
                                    method="post"
                                    action="${pageContext.request.contextPath}/collection"
                                    onsubmit="return confirm('Remove this recipe from the collection?');"
                            >
                                <input
                                        type="hidden"
                                        name="action"
                                        value="remove"
                                >

                                <input
                                        type="hidden"
                                        name="collectionId"
                                        value="<%= HtmlUtil.escapeHtml(collection.getId()) %>"
                                >

                                <input
                                        type="hidden"
                                        name="recipeId"
                                        value="<%= HtmlUtil.escapeHtml(recipe.getId()) %>"
                                >

                                <button
                                        type="submit"
                                        class="btn remove-recipe-btn"
                                >
                                    Remove
                                </button>
                            </form>

                        </div>

                    </div>

                </article>

            <% } %>

        </section>

    <% } %>

</main>

<%@ include file="partials/footer.jsp" %>

<script
        src="${pageContext.request.contextPath}/js/app.js">
</script>

</body>

</html>