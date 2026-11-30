package com.recipehub.service;

import com.recipehub.dao.UserDAO;
import com.recipehub.exception.DataAccessException;
import com.recipehub.model.User;
import com.recipehub.model.UserRole;
import com.recipehub.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserDAO userDAO;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDAO = mock(UserDAO.class);
        authService = new AuthService(userDAO);
    }

    @Test
    void rejectsMissingCredentialsWithoutCallingDao() {
        assertTrue(authService.login(null, "password").isEmpty());
        assertTrue(authService.login(" ", "password").isEmpty());
        assertTrue(authService.login("person@example.test", "").isEmpty());
        verifyNoInteractions(userDAO);
    }

    @Test
    void successfulLoginClearsPasswordHashFromReturnedUser() throws SQLException {
        String rawPassword = "CorrectPassword#1";
        User user = userWithHash(12, PasswordUtil.hashPassword(rawPassword));
        when(userDAO.findByEmail("person@example.test")).thenReturn(Optional.of(user));

        Optional<User> result = authService.login(" PERSON@example.test ", rawPassword);

        assertTrue(result.isPresent());
        assertEquals(12, result.get().getId());
        assertNull(result.get().getPasswordHash());
        verify(userDAO, never()).updatePasswordHash(anyInt(), anyString());
    }

    @Test
    void incorrectPasswordIsRejectedWithoutHashUpgrade() throws SQLException {
        User user = userWithHash(12, PasswordUtil.hashPassword("CorrectPassword#1"));
        when(userDAO.findByEmail("person@example.test")).thenReturn(Optional.of(user));

        assertTrue(authService.login("person@example.test", "incorrect").isEmpty());
        verify(userDAO, never()).updatePasswordHash(anyInt(), anyString());
    }

    @Test
    void successfulLegacyLoginUpgradesStoredHash() throws SQLException {
        String rawPassword = "legacy-password";
        User user = userWithHash(7, PasswordUtil.sha256(rawPassword));
        when(userDAO.findByEmail("person@example.test")).thenReturn(Optional.of(user));
        when(userDAO.updatePasswordHash(eq(7), anyString())).thenReturn(true);

        Optional<User> result = authService.login("person@example.test", rawPassword);

        assertTrue(result.isPresent());
        ArgumentCaptor<String> hashCaptor = ArgumentCaptor.forClass(String.class);
        verify(userDAO).updatePasswordHash(eq(7), hashCaptor.capture());
        assertTrue(hashCaptor.getValue().startsWith("pbkdf2-sha256$"));
        assertTrue(PasswordUtil.verifyPassword(rawPassword, hashCaptor.getValue()));
    }

    @Test
    void loginReturnsEmptyWhenEmailIsNotFound() throws SQLException {
        when(userDAO.findByEmail("missing@example.test")).thenReturn(Optional.empty());

        assertTrue(authService.login("missing@example.test", "password").isEmpty());
        verify(userDAO, never()).updatePasswordHash(anyInt(), anyString());
    }

    @Test
    void databaseFailureIsWrappedInDataAccessException() throws SQLException {
        when(userDAO.findByEmail("person@example.test"))
                .thenThrow(new SQLException("database detail"));

        DataAccessException exception = assertThrows(
                DataAccessException.class,
                () -> authService.login("person@example.test", "password")
        );

        assertEquals("Login could not be completed.", exception.getMessage());
        assertInstanceOf(SQLException.class, exception.getCause());
    }

    @Test
    void failedLegacyHashUpgradeDoesNotAllowLogin() throws SQLException {
        String rawPassword = "legacy-password";
        User user = userWithHash(7, PasswordUtil.sha256(rawPassword));
        when(userDAO.findByEmail("person@example.test")).thenReturn(Optional.of(user));
        when(userDAO.updatePasswordHash(eq(7), anyString())).thenReturn(false);

        assertThrows(
                DataAccessException.class,
                () -> authService.login("person@example.test", rawPassword)
        );
    }

    private static User userWithHash(int id, String hash) {
        User user = new User(id, "Test User", "person@example.test", UserRole.EXPLORER);
        user.setPasswordHash(hash);
        return user;
    }
}
