package com.library.dao;

import com.library.model.Category;
import com.library.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Data Access Object for Category entity
 */
public class CategoryDao {
    private static final Logger logger = LoggerFactory.getLogger(CategoryDao.class);

    /**
     * Create a new category in the database
     * 
     * @param category the category to create
     * @return the created category with ID set
     */
    public Category createCategory(Category category) {
        String sql = "INSERT INTO categories (name) VALUES (?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, category.getName());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Creating category failed, no rows affected.");
            }

            rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                category.setId(rs.getInt(1));
            } else {
                throw new SQLException("Creating category failed, no ID obtained.");
            }

            return category;
        } catch (SQLException e) {
            logger.error("Error creating category: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating category", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find a category by ID
     * 
     * @param id the category ID
     * @return the category or null if not found
     */
    public Category findById(int id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            rs = stmt.executeQuery();

            if (rs.next()) {
                Category category = new Category();
                category.setId(rs.getInt("id"));
                category.setName(rs.getString("name"));
                return category;
            } else {
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error finding category by ID: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding category by ID", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Find a category by name
     * 
     * @param name the category name
     * @return the category or null if not found
     */
    public Category findByName(String name) {
        String sql = "SELECT * FROM categories WHERE name = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);

            rs = stmt.executeQuery();

            if (rs.next()) {
                Category category = new Category();
                category.setId(rs.getInt("id"));
                category.setName(rs.getString("name"));
                return category;
            } else {
                return null;
            }
        } catch (SQLException e) {
            logger.error("Error finding category by name: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding category by name", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Update a category
     * 
     * @param category the category to update
     * @return true if success, false otherwise
     */
    public boolean updateCategory(Category category) {
        String sql = "UPDATE categories SET name = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, category.getName());
            stmt.setInt(2, category.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error updating category: {}", e.getMessage(), e);
            throw new RuntimeException("Error updating category", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Delete a category
     * 
     * @param id the category ID
     * @return true if success, false otherwise
     */
    public boolean deleteCategory(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("Error deleting category: {}", e.getMessage(), e);
            throw new RuntimeException("Error deleting category", e);
        } finally {
            DatabaseConnection.closeQuietly(stmt, conn);
        }
    }

    /**
     * Find all categories
     * 
     * @return list of all categories
     */
    public List<Category> findAll() {
        String sql = "SELECT * FROM categories ORDER BY name";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Category> categories = new ArrayList<>();

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                Category category = new Category();
                category.setId(rs.getInt("id"));
                category.setName(rs.getString("name"));
                categories.add(category);
            }

            return categories;
        } catch (SQLException e) {
            logger.error("Error finding all categories: {}", e.getMessage(), e);
            throw new RuntimeException("Error finding all categories", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }

    /**
     * Check if a category is in use by any books
     * 
     * @param categoryId the category ID
     * @return true if in use, false otherwise
     */
    public boolean isInUse(int categoryId) {
        String sql = "SELECT COUNT(*) FROM books WHERE category_id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, categoryId);

            rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            } else {
                return false;
            }
        } catch (SQLException e) {
            logger.error("Error checking if category is in use: {}", e.getMessage(), e);
            throw new RuntimeException("Error checking if category is in use", e);
        } finally {
            DatabaseConnection.closeQuietly(rs, stmt, conn);
        }
    }
}