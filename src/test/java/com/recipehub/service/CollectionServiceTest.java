package com.recipehub.service;

import com.recipehub.dao.CollectionDAO;
import com.recipehub.exception.DataAccessException;
import com.recipehub.exception.ValidationException;
import com.recipehub.model.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CollectionServiceTest {

    private CollectionDAO collectionDAO;
    private CollectionService collectionService;

    @BeforeEach
    void setUp() {
        collectionDAO = mock(CollectionDAO.class);
        collectionService = new CollectionService(collectionDAO);
    }

    @Test
    void createsCollectionAfterTrimmingInput() throws SQLException {
        when(collectionDAO.insert(any(Collection.class))).thenReturn(31);

        int id = collectionService.createCollection(8, "  Weeknight Meals  ", "  Quick recipes  ");

        assertEquals(31, id);
        ArgumentCaptor<Collection> captor = ArgumentCaptor.forClass(Collection.class);
        verify(collectionDAO).insert(captor.capture());
        assertEquals(8, captor.getValue().getUserId());
        assertEquals("Weeknight Meals", captor.getValue().getName());
        assertEquals("Quick recipes", captor.getValue().getDescription());
    }

    @Test
    void rejectsInvalidOrOversizedCollectionInput() {
        assertThrows(ValidationException.class,
                () -> collectionService.createCollection(0, "Favorites", ""));
        assertThrows(ValidationException.class,
                () -> collectionService.createCollection(8, "   ", ""));
        assertThrows(ValidationException.class,
                () -> collectionService.createCollection(8, "n".repeat(101), ""));
        assertThrows(ValidationException.class,
                () -> collectionService.createCollection(8, "Favorites", "d".repeat(301)));
        verifyNoInteractions(collectionDAO);
    }

    @Test
    void doesNotAddRecipeThatIsAlreadySaved() throws SQLException {
        when(collectionDAO.containsRecipe(3, 11)).thenReturn(true);

        assertFalse(collectionService.saveRecipe(3, 11));
        verify(collectionDAO, never()).addRecipe(anyInt(), anyInt());
    }

    @Test
    void addsRecipeWhenNotAlreadySaved() throws SQLException {
        when(collectionDAO.containsRecipe(3, 11)).thenReturn(false);
        when(collectionDAO.addRecipe(3, 11)).thenReturn(true);

        assertTrue(collectionService.saveRecipe(3, 11));
        verify(collectionDAO).addRecipe(3, 11);
    }

    @Test
    void rejectsInvalidCollectionAndRecipeIds() {
        assertThrows(ValidationException.class,
                () -> collectionService.saveRecipe(0, 11));
        assertThrows(ValidationException.class,
                () -> collectionService.removeRecipe(3, 0));
        assertThrows(ValidationException.class,
                () -> collectionService.containsRecipe(-1, 11));
        verifyNoInteractions(collectionDAO);
    }

    @Test
    void wrapsDatabaseErrorsWithSafeServiceMessage() throws SQLException {
        when(collectionDAO.findByUserId(8)).thenThrow(new SQLException("database detail"));

        DataAccessException exception = assertThrows(
                DataAccessException.class,
                () -> collectionService.getUserCollections(8)
        );

        assertEquals("Collections could not be loaded.", exception.getMessage());
        assertInstanceOf(SQLException.class, exception.getCause());
    }

    @Test
    void returnsCollectionsForValidUser() throws SQLException {
        List<Collection> expected = List.of(new Collection(2, 8, "Favorites", "Saved recipes"));
        when(collectionDAO.findByUserId(8)).thenReturn(expected);

        assertEquals(expected, collectionService.getUserCollections(8));
    }
}
