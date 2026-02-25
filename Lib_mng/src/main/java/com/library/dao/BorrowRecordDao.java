package com.library.dao;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.User;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data Access Object for BorrowRecord entity
 */
public class BorrowRecordDao {
    private static final Logger logger = LoggerFactory.getLogger(BorrowRecordDao.class);
    private final UserDao userDao;
    private final BookDao bookDao;

    public BorrowRecordDao() {
        this.userDao = new UserDao();
        this.bookDao = new BookDao();
    }

    /**
     * Create a new borrow record
     * 
     * @param borrowRecord the borrow record to create
     * @return the created borrow record with ID set
     */
    public BorrowRecord createBorrowRecord(BorrowRecord borrowRecord) {
        String sql = "INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, return_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, borrowRecord.getUser().getId());
            stmt.setInt(2, borrowRecord.getBook().getId());
            stmt.setDate(3, Date.valueOf(borrowRecord.getBorrowDate()));
            stmt.setDate(4, Date.valueOf(borrowRecord.getDueDate()));

            if (borrowRecord.getReturnDate() != null) {
                stmt.setDate(5, Date.valueOf(borrowRecord.getReturnDate()));
            } else {
                stmt.setNull(5, java.sql.Types.DATE);
            }

            stmt.setString(6, borrowRecord.getStatus().name());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating borrow record failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                borrowRecord.setId(rs.getInt(1));
            } else {
                throw new SQLException("Creating borrow record failed, no ID obtained.");
            }

            return borrowRecord;
        } catch (SQLException e) {
            logger.error("Error creating borrow record: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating borrow record", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find a borrow record by ID
     * 
     * @param id the borrow record ID
     * @return the borrow record or null if not found
     */
    public BorrowRecord findById(int id) {
        String sql = "SELECT * FROM borrow_records WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToBorrowRecord(rs);
            } else {
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error finding borrow record by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding borrow record by ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Update a borrow record
     * 
     * @param borrowRecord the borrow record to update
     * @return true if success, false otherwise
     */
    public boolean updateBorrowRecord(BorrowRecord borrowRecord) {
        String sql = "UPDATE borrow_records SET user_id = ?, book_id = ?, borrow_date = ?, due_date = ?, return_date = ?, status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, borrowRecord.getUser().getId());
            stmt.setInt(2, borrowRecord.getBook().getId());
            stmt.setDate(3, Date.valueOf(borrowRecord.getBorrowDate()));
            stmt.setDate(4, Date.valueOf(borrowRecord.getDueDate()));

            if (borrowRecord.getReturnDate() != null) {
                stmt.setDate(5, Date.valueOf(borrowRecord.getReturnDate()));
            } else {
                stmt.setNull(5, java.sql.Types.DATE);
            }

            stmt.setString(6, borrowRecord.getStatus().name());
            stmt.setInt(7, borrowRecord.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating borrow record: {}", e.getMessage(), e);
            throw new RuntimeException("Error updating borrow record", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Delete a borrow record
     * 
     * @param id the borrow record ID
     * @return true if success, false otherwise
     */
    public boolean deleteBorrowRecord(int id) {
        String sql = "DELETE FROM borrow_records WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting borrow record: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting borrow record", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Find all borrow records
     * 
     * @return list of all borrow records
     */
    public List<BorrowRecord> findAll() {
        String sql = "SELECT * FROM borrow_records";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

            return records;
        } catch (SQLException e) {
            logger.error("Error finding all borrow records: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding all borrow records", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find borrow records by user ID
     * 
     * @param userId the user ID
     * @return list of borrow records for the user
     */
    public List<BorrowRecord> findByUserId(int userId) {
        String sql = "SELECT * FROM borrow_records WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

            return records;
        } catch (SQLException e) {
            logger.error("Error finding borrow records by user ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding borrow records by user ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find borrow records by book ID
     * 
     * @param bookId the book ID
     * @return list of borrow records for the book
     */
    public List<BorrowRecord> findByBookId(int bookId) {
        String sql = "SELECT * FROM borrow_records WHERE book_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, bookId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

            return records;
        } catch (SQLException e) {
            logger.error("Error finding borrow records by book ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding borrow records by book ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find borrow records by status
     * 
     * @param status the status
     * @return list of borrow records with the given status
     */
    public List<BorrowRecord> findByStatus(BorrowRecord.Status status) {
        String sql = "SELECT * FROM borrow_records WHERE status = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status.name());

            rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

            return records;
        } catch (SQLException e) {
            logger.error("Error finding borrow records by status: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding borrow records by status", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find overdue borrow records (due date is before current date and status is
     * BORROWED)
     * 
     * @return list of overdue borrow records
     */
    public List<BorrowRecord> findOverdueRecords() {
        String sql = "SELECT * FROM borrow_records WHERE status = ? AND due_date < ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<BorrowRecord> records = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, BorrowRecord.Status.BORROWED.name());
            stmt.setDate(2, Date.valueOf(LocalDate.now()));

            rs = stmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToBorrowRecord(rs));
            }

            return records;
        } catch (SQLException e) {
            logger.error("Error finding overdue borrow records: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding overdue borrow records", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Check if a book is already borrowed by a user
     * 
     * @param userId the user ID
     * @param bookId the book ID
     * @return true if the book is borrowed by the user, false otherwise
     */
    public boolean isBookBorrowedByUser(int userId, int bookId) {
        String sql = "SELECT COUNT(*) FROM borrow_records WHERE user_id = ? AND book_id = ? AND status IN (?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);
            stmt.setString(3, BorrowRecord.Status.PENDING.name());
            stmt.setString(4, BorrowRecord.Status.APPROVED.name());
            stmt.setString(5, BorrowRecord.Status.BORROWED.name());
            
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            } else {
                return false;
            }
        } catch (SQLException e) {
            logger.error("Error checking if book is borrowed by user: {}", e.getMessage(), e);
            throw new RuntimeException("Error checking if book is borrowed by user", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Convert a ResultSet row to a BorrowRecord object
     */
    private BorrowRecord mapResultSetToBorrowRecord(ResultSet rs) throws SQLException {
        BorrowRecord record = new BorrowRecord();
        record.setId(rs.getInt("id"));

        // Load user and book
        User user = userDao.findById(rs.getInt("user_id"));
        Book book = bookDao.findById(rs.getInt("book_id"));

        record.setUser(user);
        record.setBook(book);

        // Load dates
        Date borrowDate = rs.getDate("borrow_date");
        if (borrowDate != null) {
            record.setBorrowDate(borrowDate.toLocalDate());
        }

        Date dueDate = rs.getDate("due_date");
        if (dueDate != null) {
            record.setDueDate(dueDate.toLocalDate());
        }

        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            record.setReturnDate(returnDate.toLocalDate());
        }

        // Load status
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            record.setStatus(BorrowRecord.Status.valueOf(statusStr));
        }

        return record;
    }
}