package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.CategoryDao;
import com.library.model.Book;
import com.library.model.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Service class for Book operations, containing business logic
 */
public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    private final BookDao bookDao;
    private final CategoryDao categoryDao;

    public BookService() {
        this.bookDao = new BookDao();
        this.categoryDao = new CategoryDao();
    }

    public Book addBook(String title, String author, int categoryId, int totalCopies, String isbn,
            String shelfLocation) {
        // Validate input
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        if (totalCopies <= 0) {
            throw new IllegalArgumentException("Total copies must be positive");
        }

        // Get category
        Category category = null;
        if (categoryId > 0) {
            category = categoryDao.findById(categoryId);
            if (category == null) {
                throw new IllegalArgumentException("Category not found with ID: " + categoryId);
            }
        }

        // Create and save the book
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setCategory(category);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(totalCopies); // Initially all copies are available
        book.setIsbn(isbn);
        book.setShelfLocation(shelfLocation);

        Book createdBook = bookDao.createBook(book);
        logger.info("Added new book: {}", title);

        return createdBook;
    }

    public boolean updateBook(int bookId, String title, String author, int categoryId,
            int totalCopies, int availableCopies, String isbn, String shelfLocation) {
        Book book = bookDao.findById(bookId);

        if (book == null) {
            logger.info("Update failed: Book not found with ID: {}", bookId);
            return false;
        }

        // Validate input
        if (title != null && !title.trim().isEmpty()) {
            book.setTitle(title);
        }

        if (author != null && !author.trim().isEmpty()) {
            book.setAuthor(author);
        }

        if (totalCopies > 0) {
            book.setTotalCopies(totalCopies);
        }

        if (availableCopies >= 0 && availableCopies <= book.getTotalCopies()) {
            book.setAvailableCopies(availableCopies);
        }

        // Update category
        if (categoryId > 0) {
            Category category = categoryDao.findById(categoryId);
            if (category != null) {
                book.setCategory(category);
            }
        } else if (categoryId == 0) {
            book.setCategory(null);
        }

        book.setIsbn(isbn);
        book.setShelfLocation(shelfLocation);

        boolean updated = bookDao.updateBook(book);
        if (updated) {
            logger.info("Updated book: {}", book.getTitle());
        } else {
            logger.error("Failed to update book: {}", book.getTitle());
        }

        return updated;
    }

    public boolean deleteBook(int bookId) {
        Book book = bookDao.findById(bookId);

        if (book == null) {
            logger.info("Delete failed: Book not found with ID: {}", bookId);
            return false;
        }

        boolean deleted = bookDao.deleteBook(bookId);
        if (deleted) {
            logger.info("Deleted book: {}", book.getTitle());
        } else {
            logger.error("Failed to delete book: {}", book.getTitle());
        }

        return deleted;
    }

    public Book getBookById(int bookId) {
        return bookDao.findById(bookId);
    }

    public List<Book> getAllBooks() {
        return bookDao.findAll();
    }

    public List<Book> searchBooks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllBooks();
        }

        return bookDao.searchBooks(query);
    }

    public List<Book> getBooksByCategory(int categoryId) {
        return bookDao.findByCategory(categoryId);
    }

    public List<Book> getAvailableBooks() {
        return bookDao.findAvailableBooks();
    }

    public boolean updateAvailableCopies(int bookId, int count) {
        Book book = bookDao.findById(bookId);

        if (book == null) {
            logger.info("Update failed: Book not found with ID: {}", bookId);
            return false;
        }

        if (count < 0 || count > book.getTotalCopies()) {
            logger.info("Update failed: Invalid available copies count: {}", count);
            return false;
        }

        boolean updated = bookDao.updateAvailableCopies(bookId, count);
        if (updated) {
            logger.info("Updated available copies for book '{}' to {}", book.getTitle(), count);
        } else {
            logger.error("Failed to update available copies for book: {}", book.getTitle());
        }

        return updated;
    }

    public Category addCategory(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        // Check if category already exists
        Category existingCategory = categoryDao.findByName(name);
        if (existingCategory != null) {
            return existingCategory;
        }

        Category category = new Category();
        category.setName(name);

        Category createdCategory = categoryDao.createCategory(category);
        logger.info("Added new category: {}", name);

        return createdCategory;
    }

    public List<Category> getAllCategories() {
        return categoryDao.findAll();
    }

    public Category getCategoryById(int categoryId) {
        return categoryDao.findById(categoryId);
    }

    public boolean deleteCategory(int categoryId) {
        return categoryDao.deleteCategory(categoryId);
    }
}