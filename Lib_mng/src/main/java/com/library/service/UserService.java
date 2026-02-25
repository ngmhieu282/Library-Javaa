package com.library.service;

import com.library.dao.UserDao;
import com.library.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for User operations, containing business logic
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDao userDao;

    public UserService() {
        this.userDao = new UserDao();
    }

    public User registerUser(String username, String password, String securityQuestion, String securityAnswer) {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }

        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }

        if (securityQuestion == null || securityQuestion.trim().isEmpty() ||
                securityAnswer == null || securityAnswer.trim().isEmpty()) {
            throw new IllegalArgumentException("Security question and answer cannot be empty");
        }

        // Check if username already exists
        if (userDao.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Create and save the user with plain text password
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(password); // Store password as plain text
        user.setRole(User.Role.USER); // Default role is USER
        user.setCreatedAt(LocalDateTime.now());
        user.setSecurityQuestion(securityQuestion);
        user.setSecurityAnswer(securityAnswer);

        return userDao.createUser(user);
    }

    public User authenticateUser(String username, String password) {
        User user = userDao.findByUsername(username);

        if (user != null && password.equals(user.getPasswordHash())) {
            logger.info("User authenticated: {}", username);
            return user;
        }

        logger.info("Authentication failed for username: {}", username);
        return null;
    }

    public boolean resetPassword(String username, String securityAnswer, String newPassword) {
        User user = userDao.findByUsername(username);

        if (user == null) {
            logger.info("Password reset failed: User not found - {}", username);
            return false;
        }

        if (securityAnswer.equals(user.getSecurityAnswer())) {
            // Store plain text password
            user.setPasswordHash(newPassword);

            boolean updated = userDao.updateUser(user);
            if (updated) {
                logger.info("Password reset successful for user: {}", username);
            } else {
                logger.error("Password reset failed for user: {}", username);
            }

            return updated;
        }

        logger.info("Password reset failed: Incorrect security answer for user - {}", username);
        return false;
    }

    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        User user = userDao.findById(userId);

        if (user == null) {
            logger.info("Password change failed: User not found - ID: {}", userId);
            return false;
        }

        if (currentPassword.equals(user.getPasswordHash())) {
            // Store plain text password
            user.setPasswordHash(newPassword);

            boolean updated = userDao.updateUser(user);
            if (updated) {
                logger.info("Password changed successfully for user: {}", user.getUsername());
            } else {
                logger.error("Password change failed for user: {}", user.getUsername());
            }

            return updated;
        }

        logger.info("Password change failed: Incorrect current password for user - {}", user.getUsername());
        return false;
    }

    public boolean updateUserRole(int userId, User.Role role) {
        User user = userDao.findById(userId);

        if (user == null) {
            logger.info("Role update failed: User not found - ID: {}", userId);
            return false;
        }

        user.setRole(role);
        boolean updated = userDao.updateUser(user);

        if (updated) {
            logger.info("Role updated to {} for user: {}", role, user.getUsername());
        } else {
            logger.error("Role update failed for user: {}", user.getUsername());
        }

        return updated;
    }

    public User getUserById(int userId) {
        return userDao.findById(userId);
    }

    public User getUserByUsername(String username) {
        return userDao.findByUsername(username);
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public boolean deleteUser(int userId) {
        return userDao.deleteUser(userId);
    }
}