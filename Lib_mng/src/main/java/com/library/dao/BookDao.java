package com.library.dao;

import com.library.model.Book;
import com.library.model.Category;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data Access Object for Book entity
 */
public class BookDao {
    private static final Logger logger = LoggerFactory.getLogger(BookDao.class);
    private final CategoryDao categoryDao;

    public BookDao() {
        this.categoryDao = new CategoryDao();
    }

    /**
     * Create a new book in the database
     * 
     * @param book the book to create
     * @return the created book with ID set
     */
    public Book createBook(Book book) {
        String sql = "INSERT INTO books (title, author, category_id, total_copies, available_copies, isbn, shelf_location) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());

            if (book.getCategory() != null) {
                stmt.setInt(3, book.getCategory().getId());
            } else {
                stmt.setNull(3, java.sql.Types.INTEGER);
            }

            stmt.setInt(4, book.getTotalCopies());
            stmt.setInt(5, book.getAvailableCopies());
            stmt.setString(6, book.getIsbn());
            stmt.setString(7, book.getShelfLocation());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating book failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                book.setId(rs.getInt(1));
            } else {
                throw new SQLException("Creating book failed, no ID obtained.");
            }

            return book;
        } catch (SQLException e) {
            logger.error("Error creating book: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating book", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find a book by its ID
     * 
     * @param id the book ID
     * @return the book or null if not found
     */
    public Book findById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToBook(rs);
            } else {
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error finding book by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding book by ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Update a book's information
     * 
     * @param book the book to update
     * @return true if success, false otherwise
     */
    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, category_id = ?, total_copies = ?, available_copies = ?, isbn = ?, shelf_location = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());

            if (book.getCategory() != null) {
                stmt.setInt(3, book.getCategory().getId());
            } else {
                stmt.setNull(3, java.sql.Types.INTEGER);
            }

            stmt.setInt(4, book.getTotalCopies());
            stmt.setInt(5, book.getAvailableCopies());
            stmt.setString(6, book.getIsbn());
            stmt.setString(7, book.getShelfLocation());
            stmt.setInt(8, book.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating book: {}", e.getMessage(), e);
            throw new RuntimeException("Error updating book", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Delete a book by its ID
     * 
     * @param id the book ID
     * @return true if deleted, false otherwise
     */
    public boolean deleteBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting book: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting book", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Get all books
     * 
     * @return list of all books
     */
    public List<Book> findAll() {
        String sql = "SELECT * FROM books";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }

            return books;
        } catch (SQLException e) {
            logger.error("Error finding all books: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding all books", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Search for books by title or author
     * 
     * @param query the search query
     * @return list of matching books
     */
    public List<Book> searchBooks(String query) {
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);

            rs = stmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }

            return books;
        } catch (SQLException e) {
            logger.error("Error searching books: {}", e.getMessage(), e);
            throw new RuntimeException("Error searching books", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find books by category
     * 
     * @param categoryId the category ID
     * @return list of books in the category
     */
    public List<Book> findByCategory(int categoryId) {
        String sql = "SELECT * FROM books WHERE category_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, categoryId);

            rs = stmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }

            return books;
        } catch (SQLException e) {
            logger.error("Error finding books by category: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding books by category", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Update the available copies count for a book
     * 
     * @param bookId the book ID
     * @param count  the new available copies count
     * @return true if updated, false otherwise
     */
    public boolean updateAvailableCopies(int bookId, int count) {
        String sql = "UPDATE books SET available_copies = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, count);
            stmt.setInt(2, bookId);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating available copies: {}", e.getMessage(), e);
            throw new RuntimeException("Error updating available copies", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Find books with available copies
     * 
     * @return list of available books
     */
    public List<Book> findAvailableBooks() {
        String sql = "SELECT * FROM books WHERE available_copies > 0";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);

            rs = stmt.executeQuery();

            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }

            return books;
        } catch (SQLException e) {
            logger.error("Error finding available books: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding available books", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Convert a ResultSet row to a Book object
     */
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));

        int categoryId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            Category category = categoryDao.findById(categoryId);
            book.setCategory(category);
        }

        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setIsbn(rs.getString("isbn"));
        book.setShelfLocation(rs.getString("shelf_location"));

        return book;
    }
}