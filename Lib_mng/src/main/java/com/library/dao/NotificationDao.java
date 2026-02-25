package com.library.dao;

import com.library.model.Notification;
import com.library.model.User;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data Access Object for Notification entity
 */
public class NotificationDao {
    private static final Logger logger = LoggerFactory.getLogger(NotificationDao.class);
    private final UserDao userDao;

    public NotificationDao() {
        this.userDao = new UserDao();
    }

    /**
     * Create a new notification in the database
     * 
     * @param notification the notification to create
     * @return the created notification with ID set
     */
    public Notification createNotification(Notification notification) {
        String sql = "INSERT INTO notifications (user_id, message, sent_at, read_flag) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, notification.getUser().getId());
            stmt.setString(2, notification.getMessage());

            // Set sent_at to current time if null
            if (notification.getSentAt() == null) {
                stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                stmt.setTimestamp(3, Timestamp.valueOf(notification.getSentAt()));
            }

            stmt.setBoolean(4, notification.isReadFlag());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating notification failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                notification.setId(rs.getInt(1));
            } else {
                throw new SQLException("Creating notification failed, no ID obtained.");
            }

            return notification;
        } catch (SQLException e) {
            logger.error("Error creating notification: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating notification", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find a notification by its ID
     * 
     * @param id the notification ID
     * @return the notification or null if not found
     */
    public Notification findById(int id) {
        String sql = "SELECT * FROM notifications WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToNotification(rs);
            } else {
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error finding notification by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding notification by ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Update a notification's information
     * 
     * @param notification the notification to update
     * @return true if success, false otherwise
     */
    public boolean updateNotification(Notification notification) {
        String sql = "UPDATE notifications SET user_id = ?, message = ?, read_flag = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, notification.getUser().getId());
            stmt.setString(2, notification.getMessage());
            stmt.setBoolean(3, notification.isReadFlag());
            stmt.setInt(4, notification.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating notification: {}", e.getMessage(), e);
            throw new RuntimeException("Error updating notification", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Delete a notification by its ID
     * 
     * @param id the notification ID
     * @return true if deleted, false otherwise
     */
    public boolean deleteNotification(int id) {
        String sql = "DELETE FROM notifications WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting notification: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting notification", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Get all notifications
     * 
     * @return list of all notifications
     */
    public List<Notification> findAll() {
        String sql = "SELECT * FROM notifications ORDER BY sent_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Notification> notifications = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }

            return notifications;
        } catch (SQLException e) {
            logger.error("Error finding all notifications: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding all notifications", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find notifications by user ID
     * 
     * @param userId the user ID
     * @return list of notifications for the user
     */
    public List<Notification> findByUserId(int userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY sent_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Notification> notifications = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }

            return notifications;
        } catch (SQLException e) {
            logger.error("Error finding notifications by user ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding notifications by user ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find unread notifications by user ID
     * 
     * @param userId the user ID
     * @return list of unread notifications for the user
     */
    public List<Notification> findUnreadByUserId(int userId) {
        String sql = "SELECT * FROM notifications WHERE user_id = ? AND read_flag = FALSE ORDER BY sent_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Notification> notifications = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }

            return notifications;
        } catch (SQLException e) {
            logger.error("Error finding unread notifications by user ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding unread notifications by user ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Mark notification as read
     * 
     * @param notificationId the notification ID
     * @return true if success, false otherwise
     */
    public boolean markAsRead(int notificationId) {
        String sql = "UPDATE notifications SET read_flag = TRUE WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, notificationId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error marking notification as read: {}", e.getMessage(), e);
            throw new RuntimeException("Error marking notification as read", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Mark all user's notifications as read
     * 
     * @param userId the user ID
     * @return number of notifications marked as read
     */
    public int markAllAsRead(int userId) {
        String sql = "UPDATE notifications SET read_flag = TRUE WHERE user_id = ? AND read_flag = FALSE";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error marking all notifications as read: {}", e.getMessage(), e);
            throw new RuntimeException("Error marking all notifications as read", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Count unread notifications for a user
     * 
     * @param userId the user ID
     * @return number of unread notifications
     */
    public int countUnreadByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND read_flag = FALSE";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            } else {
                return 0;
            }
        } catch (SQLException e) {
            logger.error("Error counting unread notifications: {}", e.getMessage(), e);
            throw new RuntimeException("Error counting unread notifications", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Delete notifications by user ID
     * 
     * @param userId the user ID
     * @return number of notifications deleted
     */
    public int deleteByUserId(int userId) {
        String sql = "DELETE FROM notifications WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting notifications by user ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting notifications by user ID", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Convert a ResultSet row to a Notification object
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getInt("id"));

        // Load user
        int userId = rs.getInt("user_id");
        User user = userDao.findById(userId);
        notification.setUser(user);

        notification.setMessage(rs.getString("message"));

        Timestamp sentAt = rs.getTimestamp("sent_at");
        if (sentAt != null) {
            notification.setSentAt(sentAt.toLocalDateTime());
        }

        notification.setReadFlag(rs.getBoolean("read_flag"));

        return notification;
    }
}