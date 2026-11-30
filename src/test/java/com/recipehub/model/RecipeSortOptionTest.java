package com.recipehub.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RecipeSortOptionTest {

    @Test
    void defaultsToNewestWhenParameterIsNull() {
        assertEquals(RecipeSortOption.NEWEST, RecipeSortOption.fromParameter(null));
    }

    @Test
    void defaultsToNewestWhenParameterIsBlank() {
        assertEquals(RecipeSortOption.NEWEST, RecipeSortOption.fromParameter("  "));
    }

    @Test
    void parsesOptionWithoutCaseSensitivity() {
        assertEquals(RecipeSortOption.TOP_RATED, RecipeSortOption.fromParameter("top_rated"));
    }

    @Test
    void exposesOnlyKnownSqlOrderExpressions() {
        assertEquals("r.created_at DESC, r.id DESC",
                RecipeSortOption.NEWEST.getSqlOrderBy());
        assertEquals("avg_rating DESC, r.created_at DESC",
                RecipeSortOption.TOP_RATED.getSqlOrderBy());
        assertEquals("(r.prep_minutes + r.cook_minutes) ASC, r.created_at DESC",
                RecipeSortOption.QUICKEST.getSqlOrderBy());
        assertEquals("r.views DESC, r.created_at DESC",
                RecipeSortOption.MOST_VIEWED.getSqlOrderBy());
    }

    @Test
    void rejectsUnknownSortParameters() {
        assertThrows(IllegalArgumentException.class,
                () -> RecipeSortOption.fromParameter("NEWEST; DROP TABLE recipes"));
    }
}
