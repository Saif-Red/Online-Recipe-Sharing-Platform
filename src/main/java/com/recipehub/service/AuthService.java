package com.recipehub.service;

import com.recipehub.dao.UserDAO;
import com.recipehub.exception.DataAccessException;
import com.recipehub.model.User;
import com.recipehub.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

public class AuthService {
    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Optional<User> login(String email, String rawPassword) {
        if (email == null || rawPassword == null
                || email.isBlank() || rawPassword.isEmpty()
                || rawPassword.length() > 1024) {
            return Optional.empty();
        }

        try {
            Optional<User> result = userDAO.findByEmail(email.trim().toLowerCase(Locale.ROOT));
            if (result.isEmpty()) {
                return Optional.empty();
            }

            User user = result.get();
            String storedHash = user.getPasswordHash();

            if (!PasswordUtil.verifyPassword(rawPassword, storedHash)) {
                return Optional.empty();
            }

            // Upgrade a legacy SHA-256 hash (or an older PBKDF2 configuration)
            // after successful authentication, without requiring a password reset.
            if (PasswordUtil.needsRehash(storedHash)) {
                String upgradedHash = PasswordUtil.hashPassword(rawPassword);
                if (!userDAO.updatePasswordHash(user.getId(), upgradedHash)) {
                    throw new SQLException("The password hash could not be upgraded.");
                }
            }

            // Never retain the password hash in the User object stored in the session.
            user.setPasswordHash(null);
            return Optional.of(user);

        } catch (SQLException e) {
            throw new DataAccessException("Login could not be completed.", e);
        }
    }
}
