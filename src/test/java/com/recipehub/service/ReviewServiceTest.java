package com.recipehub.service;

import com.recipehub.dao.ReviewDAO;
import com.recipehub.exception.DataAccessException;
import com.recipehub.exception.ValidationException;
import com.recipehub.model.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ReviewServiceTest {

    private ReviewDAO reviewDAO;
    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewDAO = mock(ReviewDAO.class);
        reviewService = new ReviewService(reviewDAO);
    }

    @Test
    void insertsNewReviewAndTrimsReviewText() throws SQLException {
        when(reviewDAO.findByRecipeAndUser(4, 9)).thenReturn(Optional.empty());

        reviewService.saveReview(4, 9, 5, "  Delicious and easy!  ");

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewDAO).insert(captor.capture());
        Review saved = captor.getValue();
        assertEquals(4, saved.getRecipeId());
        assertEquals(9, saved.getUserId());
        assertEquals(5, saved.getRating());
        assertEquals("Delicious and easy!", saved.getReviewText());
        verify(reviewDAO, never()).update(any(Review.class));
    }

    @Test
    void updatesExistingReviewInsteadOfInsertingDuplicate() throws SQLException {
        Review existing = new Review();
        existing.setId(21);
        existing.setRecipeId(4);
        existing.setUserId(9);
        existing.setRating(3);
        existing.setReviewText("Old review");
        when(reviewDAO.findByRecipeAndUser(4, 9)).thenReturn(Optional.of(existing));

        reviewService.saveReview(4, 9, 4, "  Updated review  ");

        verify(reviewDAO).update(existing);
        verify(reviewDAO, never()).insert(any(Review.class));
        assertEquals(4, existing.getRating());
        assertEquals("Updated review", existing.getReviewText());
    }

    @Test
    void rejectsInvalidRecipeUserAndRating() {
        assertThrows(ValidationException.class,
                () -> reviewService.saveReview(0, 9, 5, "Review"));
        assertThrows(ValidationException.class,
                () -> reviewService.saveReview(4, 0, 5, "Review"));
        assertThrows(ValidationException.class,
                () -> reviewService.saveReview(4, 9, 0, "Review"));
        assertThrows(ValidationException.class,
                () -> reviewService.saveReview(4, 9, 6, "Review"));
        verifyNoInteractions(reviewDAO);
    }

    @Test
    void rejectsReviewTextLongerThanOneThousandCharacters() {
        String longText = "x".repeat(1001);

        assertThrows(ValidationException.class,
                () -> reviewService.saveReview(4, 9, 5, longText));
        verifyNoInteractions(reviewDAO);
    }

    @Test
    void wrapsDatabaseErrorsWithSafeServiceMessage() throws SQLException {
        when(reviewDAO.findByRecipeAndUser(4, 9))
                .thenThrow(new SQLException("database detail"));

        DataAccessException exception = assertThrows(
                DataAccessException.class,
                () -> reviewService.saveReview(4, 9, 5, "Review")
        );

        assertEquals("Review could not be saved.", exception.getMessage());
        assertInstanceOf(SQLException.class, exception.getCause());
    }
}
