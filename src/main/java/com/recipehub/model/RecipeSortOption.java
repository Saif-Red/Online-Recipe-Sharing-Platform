package com.recipehub.model;

/**
 * Whitelisted ordering options for the public recipe feed.
 *
 * The SQL fragments are constants controlled by the application.
 * User-supplied sort values are never appended directly to SQL.
 */
public enum RecipeSortOption {
    NEWEST("r.created_at DESC, r.id DESC"),
    TOP_RATED("avg_rating DESC, r.created_at DESC"),
    QUICKEST("(r.prep_minutes + r.cook_minutes) ASC, r.created_at DESC"),
    MOST_VIEWED("r.views DESC, r.created_at DESC");

    private final String sqlOrderBy;

    RecipeSortOption(String sqlOrderBy) {
        this.sqlOrderBy = sqlOrderBy;
    }

    public String getSqlOrderBy() {
        return sqlOrderBy;
    }

    public static RecipeSortOption fromParameter(String value) {
        if (value == null || value.isBlank()) {
            return NEWEST;
        }

        return RecipeSortOption.valueOf(value.trim().toUpperCase());
    }
}
