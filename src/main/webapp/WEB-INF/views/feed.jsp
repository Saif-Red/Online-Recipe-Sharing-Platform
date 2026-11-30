<%@ page import="java.util.List" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.nio.charset.StandardCharsets" %>
<%@ page import="com.recipehub.model.Recipe" %>
<%@ page import="com.recipehub.util.HtmlUtil" %>
<%@ page contentType="text/html;charset=UTF-8" %>

<%
    String cuisine = request.getParameter("cuisine");
    String search = request.getParameter("q");
    String difficulty = (String) request.getAttribute("selectedDifficulty");
    String maxTime = (String) request.getAttribute("selectedMaxTime");
    String sort = (String) request.getAttribute("selectedSort");

    if (difficulty == null) difficulty = request.getParameter("difficulty");
    if (maxTime == null) maxTime = request.getParameter("maxTime");
    if (sort == null || sort.isBlank()) sort = "NEWEST";

    String searchParam = (search == null || search.isBlank())
            ? ""
            : "&q=" + URLEncoder.encode(search, StandardCharsets.UTF_8);

    String advancedParams = "";
    if (difficulty != null && !difficulty.isBlank()) {
        advancedParams += "&difficulty=" + URLEncoder.encode(difficulty, StandardCharsets.UTF_8);
    }
    if (maxTime != null && !maxTime.isBlank()) {
        advancedParams += "&maxTime=" + URLEncoder.encode(maxTime, StandardCharsets.UTF_8);
    }
    if (sort != null && !sort.isBlank() && !"NEWEST".equals(sort)) {
        advancedParams += "&sort=" + URLEncoder.encode(sort, StandardCharsets.UTF_8);
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Explore - RecipeHub</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recipehub-review2-phase6.css">
</head>
<body>
<%@ include file="partials/header.jsp" %>
<main class="page-shell">
    <section class="hero-row">
        <div>
            <p class="eyebrow">EXPLORE RECIPES</p>
            <h1>What's cooking today?</h1>
            <p class="muted">Find something quick for tonight or save an idea for later.</p>
        </div>
        <div class="cuisine-filters">
            <a
                    class="chip <%= (cuisine == null || cuisine.isBlank()) ? "active" : "" %>"
                    href="${pageContext.request.contextPath}/feed?q=<%= HtmlUtil.escapeHtml(search == null ? "" : URLEncoder.encode(search, StandardCharsets.UTF_8)) %><%= HtmlUtil.escapeHtml(advancedParams) %>"
            >All</a>
            <a
                    class="chip <%= "Indian".equalsIgnoreCase(cuisine) ? "active" : "" %>"
                    href="${pageContext.request.contextPath}/feed?cuisine=Indian<%= HtmlUtil.escapeHtml(searchParam) %><%= HtmlUtil.escapeHtml(advancedParams) %>"
            >Indian</a>
            <a
                    class="chip <%= "Italian".equalsIgnoreCase(cuisine) ? "active" : "" %>"
                    href="${pageContext.request.contextPath}/feed?cuisine=Italian<%= HtmlUtil.escapeHtml(searchParam) %><%= HtmlUtil.escapeHtml(advancedParams) %>"
            >Italian</a>
            <a
                    class="chip <%= "Dessert".equalsIgnoreCase(cuisine) ? "active" : "" %>"
                    href="${pageContext.request.contextPath}/feed?cuisine=Dessert<%= HtmlUtil.escapeHtml(searchParam) %><%= HtmlUtil.escapeHtml(advancedParams) %>"
            >Dessert</a>
        </div>
    </section>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert error"><%= HtmlUtil.escapeHtml(request.getAttribute("error")) %></div>
    <% } %>

    <form class="advanced-filters" action="${pageContext.request.contextPath}/feed" method="get">
        <div class="advanced-filters-heading">
            <div>
                <p class="eyebrow">FIND YOUR MATCH</p>
                <h2>Advanced discovery</h2>
            </div>
            <span class="muted small">Refine by time, difficulty and popularity</span>
        </div>

        <input type="hidden" name="q" value="<%= HtmlUtil.escapeHtml(search) %>">
        <input type="hidden" name="cuisine" value="<%= HtmlUtil.escapeHtml(cuisine) %>">

        <div class="advanced-filter-controls">
            <label class="advanced-filter-field">
                <span>Difficulty</span>
                <select name="difficulty">
                    <option value="" <%= (difficulty == null || difficulty.isBlank()) ? "selected" : "" %>>Any difficulty</option>
                    <option value="EASY" <%= "EASY".equals(difficulty) ? "selected" : "" %>>Easy</option>
                    <option value="MEDIUM" <%= "MEDIUM".equals(difficulty) ? "selected" : "" %>>Medium</option>
                    <option value="HARD" <%= "HARD".equals(difficulty) ? "selected" : "" %>>Hard</option>
                </select>
            </label>

            <label class="advanced-filter-field">
                <span>Total time</span>
                <select name="maxTime">
                    <option value="" <%= (maxTime == null || maxTime.isBlank()) ? "selected" : "" %>>Any duration</option>
                    <option value="15" <%= "15".equals(maxTime) ? "selected" : "" %>>Up to 15 minutes</option>
                    <option value="30" <%= "30".equals(maxTime) ? "selected" : "" %>>Up to 30 minutes</option>
                    <option value="45" <%= "45".equals(maxTime) ? "selected" : "" %>>Up to 45 minutes</option>
                    <option value="60" <%= "60".equals(maxTime) ? "selected" : "" %>>Up to 1 hour</option>
                    <option value="90" <%= "90".equals(maxTime) ? "selected" : "" %>>Up to 90 minutes</option>
                    <option value="120" <%= "120".equals(maxTime) ? "selected" : "" %>>Up to 2 hours</option>
                    <option value="240" <%= "240".equals(maxTime) ? "selected" : "" %>>Up to 4 hours</option>
                </select>
            </label>

            <label class="advanced-filter-field">
                <span>Sort recipes</span>
                <select name="sort">
                    <option value="NEWEST" <%= "NEWEST".equals(sort) ? "selected" : "" %>>Newest first</option>
                    <option value="TOP_RATED" <%= "TOP_RATED".equals(sort) ? "selected" : "" %>>Top rated</option>
                    <option value="QUICKEST" <%= "QUICKEST".equals(sort) ? "selected" : "" %>>Quickest first</option>
                    <option value="MOST_VIEWED" <%= "MOST_VIEWED".equals(sort) ? "selected" : "" %>>Most viewed</option>
                </select>
            </label>

            <div class="advanced-filter-actions">
                <button class="btn primary" type="submit">Apply filters</button>
                <a class="text-btn" href="${pageContext.request.contextPath}/feed">Reset</a>
            </div>
        </div>
    </form>

    <div class="content-grid">
        <section>
            <div class="section-head">
                <div>
                    <h2>Fresh from the community</h2>
                    <p class="muted small">Approved recipes selected for you</p>
                </div>
                <span class="pill">Community feed</span>
            </div>
            <div class="recipe-grid">
                <%
                    List<Recipe> recipes = (List<Recipe>) request.getAttribute("recipes");
                    if (recipes != null && !recipes.isEmpty()) {
                        for (Recipe recipe : recipes) {
                %>
                <article class="recipe-card">
                    <a href="${pageContext.request.contextPath}/recipe?id=<%= HtmlUtil.escapeHtml(recipe.getId()) %>">
                        <img class="recipe-image"
                             src="<%= HtmlUtil.escapeHtml(HtmlUtil.safeImageUrl(recipe.getImageUrl(), request.getContextPath())) %>"
                             alt="<%= HtmlUtil.escapeHtml(recipe.getTitle()) %>">
                    </a>
                    <div class="recipe-card-body">
                        <div class="meta-row">
                            <span><%= HtmlUtil.escapeHtml(recipe.getCuisine()) %></span>
                            <span><%= HtmlUtil.escapeHtml(recipe.getDifficulty().name().toLowerCase()) %></span>
                        </div>
                        <h3><a href="${pageContext.request.contextPath}/recipe?id=<%= HtmlUtil.escapeHtml(recipe.getId()) %>"><%= HtmlUtil.escapeHtml(recipe.getTitle()) %></a></h3>
                        <p class="muted two-line"><%= HtmlUtil.escapeHtml(recipe.getDescription()) %></p>
                        <div class="card-footer">
                            <span>★ <%= HtmlUtil.escapeHtml(String.format("%.1f", recipe.getAverageRating())) %></span>
                            <span><%= HtmlUtil.escapeHtml(recipe.getPrepMinutes() + recipe.getCookMinutes()) %> min</span>
                            <span><%= HtmlUtil.escapeHtml(recipe.getViews()) %> views</span>
                        </div>
                    </div>
                </article>
                <%      }
                    } else { %>
                <div class="empty-state">No recipes matched your filters. Try changing the difficulty or time limit.</div>
                <% } %>
            </div>
        </section>

        <aside class="sidebar-stack">
            <div class="side-card">
                <p class="eyebrow">PLATFORM IDEA</p>
                <h3>Three roles, one community.</h3>
                <div class="role-line"><span class="dot admin"></span><div><strong>Admin</strong><small>Moderation & settings</small></div></div>
                <div class="role-line"><span class="dot contributor"></span><div><strong>Contributor</strong><small>Share & manage recipes</small></div></div>
                <div class="role-line"><span class="dot explorer"></span><div><strong>Explorer</strong><small>Discover & collect</small></div></div>
            </div>
            <div class="side-card muted-box">
                <p class="eyebrow">RECIPE DISCOVERY</p>
                <p>Combine search, cuisine, difficulty, preparation time and community ratings to find the right recipe.</p>
            </div>
        </aside>
    </div>
</main>
<%@ include file="partials/footer.jsp" %>
</body>
</html>
