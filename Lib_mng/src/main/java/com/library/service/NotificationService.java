package com.library.service;

import com.library.dao.NotificationDao;
import com.library.model.Notification;
import com.library.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for Notification operations
 */
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationDao notificationDao;

    public NotificationService() {
        this.notificationDao = new NotificationDao();
    }

    /**
     * Send a notification to a user
     * 
     * @param userId  the user ID
     * @param message the notification message
     * @return the created notification
     */
    public Notification sendNotification(int userId, String message) {
        if (message == null || message.trim().isEmpty()) {
            logger.error("Cannot send empty notification");
            throw new IllegalArgumentException("Notification message cannot be empty");
        }

        User user = new User();
        user.setId(userId);

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setSentAt(LocalDateTime.now());
        notification.setReadFlag(false);

        Notification createdNotification = notificationDao.createNotification(notification);
        if (createdNotification != null) {
            logger.info("Notification sent to user ID {}: {}", userId, message);
        } else {
            logger.error("Failed to send notification to user ID {}", userId);
        }

        return createdNotification;
    }

    /**
     * Mark a notification as read
     * 
     * @param notificationId the notification ID
     * @return true if marked as read, false otherwise
     */
    public boolean markAsRead(int notificationId) {
        boolean updated = notificationDao.markAsRead(notificationId);
        if (updated) {
            logger.info("Notification ID {} marked as read", notificationId);
        } else {
            logger.error("Failed to mark notification ID {} as read", notificationId);
        }
        return updated;
    }

    /**
     * Mark all notifications for a user as read
     * 
     * @param userId the user ID
     * @return number of notifications marked as read
     */
    public int markAllAsRead(int userId) {
        int count = notificationDao.markAllAsRead(userId);
        logger.info("Marked {} notifications as read for user ID {}", count, userId);
        return count;
    }

    /**
     * Get notifications for a user
     * 
     * @param userId the user ID
     * @return list of notifications for the user
     */
    public List<Notification> getNotificationsForUser(int userId) {
        return notificationDao.findByUserId(userId);
    }

    /**
     * Get unread notifications for a user
     * 
     * @param userId the user ID
     * @return list of unread notifications for the user
     */
    public List<Notification> getUnreadNotificationsForUser(int userId) {
        return notificationDao.findUnreadByUserId(userId);
    }

    /**
     * Delete a notification
     * 
     * @param notificationId the notification ID
     * @return true if deleted, false otherwise
     */
    public boolean deleteNotification(int notificationId) {
        boolean deleted = notificationDao.deleteNotification(notificationId);
        if (deleted) {
            logger.info("Notification ID {} deleted", notificationId);
        } else {
            logger.error("Failed to delete notification ID {}", notificationId);
        }
        return deleted;
    }
}