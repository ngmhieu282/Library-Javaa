package com.library.dao;

import com.library.model.Book;
import com.library.model.Comment;
import com.library.model.User;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data Access Object for Comment entity
 */
public class CommentDao {
    private static final Logger logger = LoggerFactory.getLogger(CommentDao.class);
    private final UserDao userDao;
    private final BookDao bookDao;

    public CommentDao() {
        this.userDao = new UserDao();
        this.bookDao = new BookDao();
    }

    public Comment createComment(Comment comment) {
        String sql = "INSERT INTO comments (user_id, book_id, content, created_at) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, comment.getUser().getId());
            stmt.setInt(2, comment.getBook().getId());
            stmt.setString(3, comment.getContent());

            // Set created_at to current time if null
            if (comment.getCreatedAt() == null) {
                stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                stmt.setTimestamp(4, Timestamp.valueOf(comment.getCreatedAt()));
            }

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating comment failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                comment.setId(rs.getInt(1));
            } else {
                throw new SQLException("Creating comment failed, no ID obtained.");
            }

            return comment;
        } catch (SQLException e) {
            logger.error("Error creating comment: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating comment", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    public Comment findById(int id) {
        String sql = "SELECT * FROM comments WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToComment(rs);
            } else {
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error finding comment by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding comment by ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    public boolean updateComment(int id, String content, int userId) {
        String sql = "UPDATE comments SET content = ? WHERE id = ? AND user_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, content);
            stmt.setInt(2, id);
            stmt.setInt(3, userId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating comment: {}", e.getMessage(), e);
            throw new RuntimeException("Error updating comment", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    public boolean deleteComment(int id, int userId, boolean isAdmin) {
        String sql;
        if (isAdmin) {
            // Admins can delete any comment
            sql = "DELETE FROM comments WHERE id = ?";
        } else {
            // Regular users can only delete their own comments
            sql = "DELETE FROM comments WHERE id = ? AND user_id = ?";
        }

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            if (!isAdmin) {
                stmt.setInt(2, userId);
            }

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting comment: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting comment", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    public List<Comment> findByBookId(int bookId) {
        String sql = "SELECT * FROM comments WHERE book_id = ? ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Comment> comments = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, bookId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                comments.add(mapResultSetToComment(rs));
            }

            return comments;
        } catch (SQLException e) {
            logger.error("Error finding comments by book ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding comments by book ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    public List<Comment> findByUserId(int userId) {
        String sql = "SELECT * FROM comments WHERE user_id = ? ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Comment> comments = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                comments.add(mapResultSetToComment(rs));
            }

            return comments;
        } catch (SQLException e) {
            logger.error("Error finding comments by user ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding comments by user ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    public List<Comment> findAll() {
        String sql = "SELECT * FROM comments ORDER BY created_at DESC";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Comment> comments = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                comments.add(mapResultSetToComment(rs));
            }

            return comments;
        } catch (SQLException e) {
            logger.error("Error finding all comments: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding all comments", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    public int deleteByBookId(int bookId) {
        String sql = "DELETE FROM comments WHERE book_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, bookId);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting comments by book ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting comments by book ID", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    public int deleteByUserId(int userId) {
        String sql = "DELETE FROM comments WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            return stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error deleting comments by user ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting comments by user ID", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    private Comment mapResultSetToComment(ResultSet rs) throws SQLException {
        Comment comment = new Comment();
        comment.setId(rs.getInt("id"));

        // Load user
        User user = userDao.findById(rs.getInt("user_id"));
        comment.setUser(user);

        // Load book
        Book book = bookDao.findById(rs.getInt("book_id"));
        comment.setBook(book);

        comment.setContent(rs.getString("content"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            comment.setCreatedAt(createdAt.toLocalDateTime());
        }

        return comment;
    }
}