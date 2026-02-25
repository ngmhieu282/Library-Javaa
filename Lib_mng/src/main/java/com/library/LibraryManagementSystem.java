package com.library;

import com.library.model.*;
import com.library.service.*;
import com.library.util.DatabaseConnection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;


public class LibraryManagementSystem {
    private static final Logger logger = LoggerFactory.getLogger(LibraryManagementSystem.class);
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final UserService userService;
    private final BookService bookService;
    private final BorrowService borrowService;
    private final NotificationService notificationService;
    private final CommentService commentService;

    private User currentUser;

    public LibraryManagementSystem() {
        this.userService = new UserService();
        this.bookService = new BookService();
        this.borrowService = new BorrowService();
        this.notificationService = new NotificationService();
        this.commentService = new CommentService();
        this.currentUser = null;
    }

    public static void main(String[] args) {
        LibraryManagementSystem system = new LibraryManagementSystem();
        system.start();
    }

    
    public void start() {
        printWelcomeMessage();

        initializeDatabase();

        setupAdminUser();

        while (true) {
            if (currentUser == null) {
                showAuthMenu();
            } else {
                checkForNotifications();

                if (currentUser.getRole() == User.Role.ADMIN) {
                    showAdminMenu();
                } else {
                    showUserMenu();
                }
            }
        }
    }


    private void initializeDatabase() {
        try {
            DatabaseConnection.executeSqlScript("db_init.sql");

            logger.info("Database initialized successfully with schema and sample data");
        } catch (Exception e) {
            logger.error("Error initializing database: {}", e.getMessage(), e);
        }
    }

    /**
     * Print welcome message
     */
    private void printWelcomeMessage() {
        System.out.println();
        System.out.println("===================================");
        System.out.println("     LIBRARY MANAGEMENT SYSTEM     ");
        System.out.println("===================================");
        System.out.println();
        System.out.println("Welcome to your digital library management solution!");
        System.out.println();
    }

    
    private void setupAdminUser() {
        try {
            User adminUser = userService.getUserByUsername("admin");
            if (adminUser == null) {
                userService.registerUser("admin", "admin123", "What is the default admin username?", "admin");
                User admin = userService.getUserByUsername("admin");
                userService.updateUserRole(admin.getId(), User.Role.ADMIN);
                logger.info("Admin user created successfully");
            }
        } catch (Exception e) {
            logger.error("Error creating admin user: {}", e.getMessage(), e);
        }
    }

    
    private void showAuthMenu() {
        printHeader("Authentication Menu");
        printDivider();
        printMenuOption(1, "Login");
        printMenuOption(2, "Register");
        printMenuOption(3, "Reset Password");
        printExitOption(0, "Exit");
        printDivider();
        printPrompt("Enter choice:");

        int choice = readIntInput();
        switch (choice) {
            case 1:
                login();
                break;
            case 2:
                register();
                break;
            case 3:
                resetPassword();
                break;
            case 0:
                exitApplication();
                break;
            default:
                printError("Invalid choice. Please try again.");
        }
    }

    
    private void showUserMenu() {
        printHeader("User Menu");
        printDivider();
        printMenuOption(1, "Search Books");
        printMenuOption(2, "View Categories");
        printMenuOption(3, "View Book Details");
        printMenuOption(4, "Request to Borrow a Book");
        printMenuOption(5, "View My Borrowed Books");
        printMenuOption(6, "Return a Book");
        printMenuOption(7, "Extend Due Date");
        printMenuOption(8, "View My Comments");
        printMenuOption(9, "Change Password");
        printMenuOption(10, "View Notifications");
        printExitOption(0, "Logout");
        printDivider();
        printPrompt("Enter choice:");

        int choice = readIntInput();
        switch (choice) {
            case 1:
                searchBooks();
                break;
            case 2:
                viewCategories();
                break;
            case 3:
                viewBookDetails();
                break;
            case 4:
                requestToBorrowBook();
                break;
            case 5:
                viewMyBorrowedBooks();
                break;
            case 6:
                returnBook();
                break;
            case 7:
                extendDueDate();
                break;
            case 8:
                viewMyComments();
                break;
            case 9:
                changePassword();
                break;
            case 10:
                viewNotifications();
                break;
            case 0:
                logout();
                break;
            default:
                printError("Invalid choice. Please try again.");
        }
    }

    
    private void showAdminMenu() {
        printHeader("Admin Menu");
        printDivider();
        printMenuOption(1, "Manage Books");
        printMenuOption(2, "Manage Categories");
        printMenuOption(3, "Manage Users");
        printMenuOption(4, "Manage Borrow Requests");
        printMenuOption(5, "Search Books");
        printMenuOption(6, "View All Borrowed Books");
        printMenuOption(7, "Check for Overdue Books");
        printMenuOption(8, "View All Comments");
        printMenuOption(9, "Change Password");
        printMenuOption(10, "View Notifications");
        printExitOption(0, "Logout");
        printDivider();
        printPrompt("Enter choice:");

        int choice = readIntInput();
        switch (choice) {
            case 1:
                manageBooks();
                break;
            case 2:
                manageCategories();
                break;
            case 3:
                manageUsers();
                break;
            case 4:
                manageBorrowRequests();
                break;
            case 5:
                searchBooks();
                break;
            case 6:
                viewAllBorrowedBooks();
                break;
            case 7:
                checkOverdueBooks();
                break;
            case 8:
                viewAllComments();
                break;
            case 9:
                changePassword();
                break;
            case 10:
                viewNotifications();
                break;
            case 0:
                logout();
                break;
            default:
                printError("Invalid choice. Please try again.");
        }
    }

    /*
     * Authentication methods
     */

    
    private void login() {
        printHeader("Login");
        printPrompt("Username");
        String username = scanner.nextLine().trim();
        printPrompt("Password");
        String password = scanner.nextLine().trim();

        try {
            User user = userService.authenticateUser(username, password);
            if (user != null) {
                currentUser = user;
                printSuccess("Login successful. Welcome, " + user.getUsername() + "!");
                logger.info("User logged in: {}", username);
            } else {
                printError("Login failed. Invalid username or password.");
            }
        } catch (Exception e) {
            printError("Login error: " + e.getMessage());
            logger.error("Login error: {}", e.getMessage(), e);
        }
    }

    
    private void register() {
        printHeader("Register New User");
        printPrompt("Username");
        String username = scanner.nextLine().trim();
        printPrompt("Password");
        String password = scanner.nextLine().trim();
        printPrompt("Security Question");
        String securityQuestion = scanner.nextLine().trim();
        printPrompt("Security Answer");
        String securityAnswer = scanner.nextLine().trim();

        try {
            User user = userService.registerUser(username, password, securityQuestion, securityAnswer);
            printSuccess("Registration successful! You can now login.");
            logger.info("New user registered: {}", username);
        } catch (IllegalArgumentException e) {
            printError("Registration failed: " + e.getMessage());
        } catch (Exception e) {
            printError("Registration error: " + e.getMessage());
            logger.error("Registration error: {}", e.getMessage(), e);
        }
    }

    
    private void resetPassword() {
        printHeader("Reset Password");
        printPrompt("Username");
        String username = scanner.nextLine().trim();

        try {
            User user = userService.getUserByUsername(username);
            if (user == null) {
                printError("User not found. Please check the username and try again.");
                return;
            }

            printInfo("Security Question: " + user.getSecurityQuestion());
            printPrompt("Security Answer");
            String securityAnswer = scanner.nextLine().trim();
            printPrompt("New Password");
            String newPassword = scanner.nextLine().trim();

            boolean reset = userService.resetPassword(username, securityAnswer, newPassword);
            if (reset) {
                printSuccess("Password reset successful! You can now login with your new password.");
                logger.info("Password reset for user: {}", username);
            } else {
                printError("Password reset failed. Incorrect security answer.");
            }
        } catch (Exception e) {
            printError("Password reset error: " + e.getMessage());
            logger.error("Password reset error: {}", e.getMessage(), e);
        }
    }

    
    private void logout() {
        if (currentUser != null) {
            String username = currentUser.getUsername();
            currentUser = null;
            System.out.println("Logged out successfully. Goodbye, " + username + "!");
            logger.info("User logged out: {}", username);
        }
    }


    private void changePassword() {
        printHeader("Change Password");
        printPrompt("Current Password");
        String currentPassword = scanner.nextLine().trim();
        printPrompt("New Password");
        String newPassword = scanner.nextLine().trim();

        try {
            boolean changed = userService.changePassword(currentUser.getId(), currentPassword, newPassword);
            if (changed) {
                printSuccess("Password changed successfully!");
                logger.info("Password changed for user: {}", currentUser.getUsername());
            } else {
                printError("Password change failed. Incorrect current password.");
            }
        } catch (Exception e) {
            printError("Password change error: " + e.getMessage());
            logger.error("Password change error: {}", e.getMessage(), e);
        }
    }

    /*
     * Book operations methods
     */

    
    private void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.print("Enter search term (title/author) or leave empty to view all: ");
        String query = scanner.nextLine().trim();

        try {
            List<Book> books = bookService.searchBooks(query);
            if (books.isEmpty()) {
                System.out.println("No books found matching your search.");
            } else {
                displayBookList(books);
            }
        } catch (Exception e) {
            System.out.println("Search error: " + e.getMessage());
            logger.error("Search error: {}", e.getMessage(), e);
        }
    }

    /**
     * Display a list of books with formatted table
     */
    private void displayBookList(List<Book> books) {
        printHeader("Book List");
        
        // Table header
        String headerFormat = "%-5s %-25s %-15s %-12s %-10s %-10s %-15s %-15s";
        String headerDivider = "-".repeat(115);
        
        System.out.printf(headerFormat,
                "ID", "Title", "Author", "Category", "Available", "Total", "ISBN", "Location");
        System.out.println();
        System.out.println(headerDivider);

        // Table rows
        for (Book book : books) {
            System.out.printf("%-5d %-25s %-15s %-12s %-10d %-10d %-15s %-15s\n",
                    book.getId(),
                    truncateString(book.getTitle(), 24),
                    truncateString(book.getAuthor(), 14),
                    book.getCategory() != null ? truncateString(book.getCategory().getName(), 11) : "Uncategorized",
                    book.getAvailableCopies(),
                    book.getTotalCopies(),
                    book.getIsbn() != null ? truncateString(book.getIsbn(), 14) : "N/A",
                    book.getShelfLocation() != null ? truncateString(book.getShelfLocation(), 14) : "N/A");
        }

        printDivider();
        printInfo("Total books: " + books.size());
        System.out.println();
        printPrompt("Press Enter to continue...");
        scanner.nextLine();
    }

    /**
     * Display a list of borrow records with formatted table
     */
    private void displayBorrowRecords(List<BorrowRecord> records, boolean showUserColumn) {
        if (records.isEmpty()) {
            printInfo("No borrow records found.");
            return;
        }
        
        // Table header format
        String headerFormat = showUserColumn ? 
            "%-5s %-15s %-30s %-15s %-15s %-15s %-10s" : 
            "%-5s %-30s %-15s %-15s %-15s %-10s";
        
        String headerDivider = "-".repeat(showUserColumn ? 115 : 95);
        
        if (showUserColumn) {
            System.out.printf(headerFormat,
                "ID", "User", "Book Title", "Borrow Date", "Due Date", "Return Date", "Status");
        } else {
            System.out.printf(headerFormat,
                "ID", "Book Title", "Borrow Date", "Due Date", "Return Date", "Status");
        }
        System.out.println();
        System.out.println(headerDivider);

        // Table rows
        for (BorrowRecord record : records) {
            if (showUserColumn) {
                System.out.printf("%-5d %-15s %-30s %-15s %-15s %-15s %-10s\n",
                    record.getId(),
                    record.getUser().getUsername(),
                    truncateString(record.getBook().getTitle(), 29),
                    record.getBorrowDate(),
                    record.getDueDate(),
                    record.getReturnDate() != null ? record.getReturnDate() : "-",
                    record.getStatus());
            } else {
                System.out.printf("%-5d %-30s %-15s %-15s %-15s %-10s\n",
                    record.getId(),
                    truncateString(record.getBook().getTitle(), 29),
                    record.getBorrowDate(),
                    record.getDueDate(),
                    record.getReturnDate() != null ? record.getReturnDate() : "-",
                    record.getStatus());
            }
        }
        printDivider();
        printInfo("Total records: " + records.size());
    }

    /**
     * View details of a specific book
     */
    private void viewBookDetails() {
        System.out.println("\n--- View Book Details ---");
        System.out.print("Enter Book ID: ");
        int bookId = readIntInput();

        try {
            Book book = bookService.getBookById(bookId);
            if (book == null) {
                System.out.println("Book not found. Please check the ID.");
                return;
            }

            System.out.println("\n=== Book Details ===");
            System.out.println("ID: " + book.getId());
            System.out.println("Title: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println(
                    "Category: " + (book.getCategory() != null ? book.getCategory().getName() : "Uncategorized"));
            System.out.println("ISBN: " + (book.getIsbn() != null ? book.getIsbn() : "N/A"));
            System.out
                    .println("Shelf Location: " + (book.getShelfLocation() != null ? book.getShelfLocation() : "N/A"));
            System.out.println("Available Copies: " + book.getAvailableCopies());
            System.out.println("Total Copies: " + book.getTotalCopies());

            // Display comments for the book
            List<Comment> comments = commentService.getCommentsForBook(bookId);
            if (!comments.isEmpty()) {
                System.out.println("\n--- Comments ---");
                for (Comment comment : comments) {
                    System.out.println(comment.getUser().getUsername() + " (" +
                            comment.getCreatedAt() + "): " + comment.getContent());
                }
            } else {
                System.out.println("\nNo comments for this book yet.");
            }

            // Option to add a comment
            if (currentUser != null) {
                System.out.print("\nWould you like to add a comment? (y/n): ");
                String answer = scanner.nextLine().trim().toLowerCase();
                if (answer.equals("y")) {
                    System.out.print("Enter your comment: ");
                    String content = scanner.nextLine().trim();
                    if (!content.isEmpty()) {
                        commentService.addComment(currentUser.getId(), bookId, content);
                        System.out.println("Comment added successfully!");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error viewing book details: " + e.getMessage());
            logger.error("Error viewing book details: {}", e.getMessage(), e);
        }
    }

    /**
     * Request to borrow a book
     */
    private void requestToBorrowBook() {
        System.out.println("\n--- Request to Borrow a Book ---");
        System.out.print("Enter Book ID: ");
        int bookId = readIntInput();

        try {
            Book book = bookService.getBookById(bookId);
            if (book == null) {
                System.out.println("Book not found. Please check the ID.");
                return;
            }

            if (book.getAvailableCopies() <= 0) {
                System.out.println("Sorry, no copies available for borrowing at the moment.");
                return;
            }

            BorrowRecord record = borrowService.requestToBorrow(currentUser.getId(), bookId);
            if (record != null) {
                System.out.println("Request to borrow '" + book.getTitle() + "' submitted successfully!");
                System.out.println("Your request will be processed by a librarian.");
            } else {
                System.out.println(
                        "Failed to submit borrow request. You may already have a pending request or have borrowed this book.");
            }
        } catch (Exception e) {
            System.out.println("Error requesting book: " + e.getMessage());
            logger.error("Error requesting book: {}", e.getMessage(), e);
        }
    }

    /**
     * View books borrowed by the current user
     */
    private void viewMyBorrowedBooks() {
        try {
            List<BorrowRecord> records = borrowService.getBorrowRecordsByUser(currentUser.getId());

            if (records.isEmpty()) {
                System.out.println("You have no borrow records.");
                return;
            }

            System.out.println("\n--- My Borrowed Books ---");
            displayBorrowRecords(records, false);
        } catch (Exception e) {
            System.out.println("Error viewing borrowed books: " + e.getMessage());
            logger.error("Error viewing borrowed books: {}", e.getMessage(), e);
        }
    }

    /**
     * Return a borrowed book
     */
    private void returnBook() {
        try {
            List<BorrowRecord> records = borrowService.getBorrowRecordsByUser(currentUser.getId());
            List<BorrowRecord> activeRecords = new ArrayList<>();

            for (BorrowRecord record : records) {
                if (record.getStatus() == BorrowRecord.Status.BORROWED ||
                        record.getStatus() == BorrowRecord.Status.OVERDUE) {
                    activeRecords.add(record);
                }
            }

            if (activeRecords.isEmpty()) {
                System.out.println("You have no books to return.");
                return;
            }

            System.out.println("\n--- Return a Book ---");
            displayBorrowRecords(activeRecords, false);

            System.out.print("Enter the ID of the book to return (0 to cancel): ");
            int recordId = readIntInput();

            if (recordId == 0) {
                return;
            }

            boolean isValidRecord = activeRecords.stream().anyMatch(r -> r.getId() == recordId);
            if (!isValidRecord) {
                System.out.println("Invalid record ID. Please try again.");
                return;
            }

            boolean returned = borrowService.returnBook(recordId);
            if (returned) {
                System.out.println("Book returned successfully!");
            } else {
                System.out.println("Failed to return the book. Please try again or contact a librarian.");
            }
        } catch (Exception e) {
            System.out.println("Error returning book: " + e.getMessage());
            logger.error("Error returning book: {}", e.getMessage(), e);
        }
    }

    /**
     * Extend due date for a borrowed book
     */
    private void extendDueDate() {
        try {
            List<BorrowRecord> records = borrowService.getBorrowRecordsByUser(currentUser.getId());
            List<BorrowRecord> eligibleRecords = new ArrayList<>();

            for (BorrowRecord record : records) {
                if (record.getStatus() == BorrowRecord.Status.BORROWED &&
                        !LocalDate.now().isAfter(record.getDueDate())) {
                    eligibleRecords.add(record);
                }
            }

            if (eligibleRecords.isEmpty()) {
                System.out.println("You have no books eligible for due date extension.");
                return;
            }

            System.out.println("\n--- Extend Due Date ---");
            displayBorrowRecords(eligibleRecords, false);

            System.out.print("Enter the ID of the book to extend (0 to cancel): ");
            int recordId = readIntInput();

            if (recordId == 0) {
                return;
            }

            boolean isValidRecord = eligibleRecords.stream().anyMatch(r -> r.getId() == recordId);
            if (!isValidRecord) {
                System.out.println("Invalid record ID. Please try again.");
                return;
            }

            boolean extended = borrowService.extendDueDate(recordId);
            if (extended) {
                System.out.println("Due date extended successfully!");

                // Display new due date
                BorrowRecord record = borrowService.getBorrowRecordsByUser(currentUser.getId())
                        .stream()
                        .filter(r -> r.getId() == recordId)
                        .findFirst()
                        .orElse(null);

                if (record != null) {
                    System.out.println("New due date: " + record.getDueDate());
                }
            } else {
                System.out.println(
                        "Failed to extend the due date. The book may be overdue or there are pending requests for it.");
            }
        } catch (Exception e) {
            System.out.println("Error extending due date: " + e.getMessage());
            logger.error("Error extending due date: {}", e.getMessage(), e);
        }
    }

    /**
     * View comments made by the current user
     */
    private void viewMyComments() {
        try {
            List<Comment> comments = commentService.getCommentsByUser(currentUser.getId());

            if (comments.isEmpty()) {
                System.out.println("You have not made any comments yet.");
                return;
            }

            System.out.println("\n--- My Comments ---");
            System.out.printf("%-5s %-30s %-20s %-30s\n",
                    "ID", "Book Title", "Date", "Comment");
            System.out.println("---------------------------------------------------------------------------------");

            for (Comment comment : comments) {
                System.out.printf("%-5d %-30s %-20s %-30s\n",
                        comment.getId(),
                        truncateString(comment.getBook().getTitle(), 29),
                        comment.getCreatedAt(),
                        truncateString(comment.getContent(), 29));
            }

            System.out.println("\nOptions:");
            System.out.println("1. Edit a comment");
            System.out.println("2. Delete a comment");
            System.out.println("0. Back to menu");
            System.out.print("Enter choice:");

            int choice = readIntInput();
            switch (choice) {
                case 1:
                    editComment(comments);
                    break;
                case 2:
                    deleteComment(comments);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error viewing comments: " + e.getMessage());
            logger.error("Error viewing comments: {}", e.getMessage(), e);
        }
    }

    /**
     * Edit a comment
     */
    private void editComment(List<Comment> comments) {
        System.out.print("Enter comment ID to edit: ");
        int commentId = readIntInput();

        boolean isValidComment = comments.stream().anyMatch(c -> c.getId() == commentId);
        if (!isValidComment) {
            System.out.println("Invalid comment ID. Please try again.");
            return;
        }

        System.out.print("Enter new comment content: ");
        String content = scanner.nextLine().trim();

        if (content.isEmpty()) {
            System.out.println("Comment cannot be empty. Operation cancelled.");
            return;
        }

        try {
            boolean updated = commentService.updateComment(commentId, content, currentUser.getId());
            if (updated) {
                System.out.println("Comment updated successfully!");
            } else {
                System.out.println("Failed to update comment. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error updating comment: " + e.getMessage());
            logger.error("Error updating comment: {}", e.getMessage(), e);
        }
    }

    /**
     * Delete a comment
     */
    private void deleteComment(List<Comment> comments) {
        System.out.print("Enter comment ID to delete: ");
        int commentId = readIntInput();

        boolean isValidComment = comments.stream().anyMatch(c -> c.getId() == commentId);
        if (!isValidComment) {
            System.out.println("Invalid comment ID. Please try again.");
            return;
        }

        System.out.print("Are you sure you want to delete this comment? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (!confirm.equals("y")) {
            System.out.println("Operation cancelled.");
            return;
        }

        try {
            boolean deleted = commentService.deleteComment(commentId, currentUser.getId(),
                    currentUser.getRole() == User.Role.ADMIN);
            if (deleted) {
                System.out.println("Comment deleted successfully!");
            } else {
                System.out.println("Failed to delete comment. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error deleting comment: " + e.getMessage());
            logger.error("Error deleting comment: {}", e.getMessage(), e);
        }
    }

    /**
     * View categories
     */
    private void viewCategories() {
        try {
            List<Category> categories = bookService.getAllCategories();

            if (categories.isEmpty()) {
                System.out.println("No categories found.");
                return;
            }

            System.out.println("\n--- Categories ---");
            System.out.printf("%-5s %-30s\n", "ID", "Name");
            System.out.println("--------------------------------------");

            for (Category category : categories) {
                System.out.printf("%-5d %-30s\n", category.getId(), category.getName());
            }

            System.out.print("\nEnter category ID to view books (0 to cancel): ");
            int categoryId = readIntInput();

            if (categoryId == 0) {
                return;
            }

            boolean isValidCategory = categories.stream().anyMatch(c -> c.getId() == categoryId);
            if (!isValidCategory) {
                System.out.println("Invalid category ID. Please try again.");
                return;
            }

            List<Book> books = bookService.getBooksByCategory(categoryId);
            if (books.isEmpty()) {
                System.out.println("No books found in this category.");
            } else {
                displayBookList(books);
            }
        } catch (Exception e) {
            System.out.println("Error viewing categories: " + e.getMessage());
            logger.error("Error viewing categories: {}", e.getMessage(), e);
        }
    }

    /**
     * View notifications for the current user
     */
    private void viewNotifications() {
        try {
            List<Notification> notifications = notificationService.getNotificationsForUser(currentUser.getId());

            if (notifications.isEmpty()) {
                System.out.println("You have no notifications.");
                return;
            }

            System.out.println("\n--- Notifications ---");
            System.out.printf("%-5s %-50s %-20s %-7s\n",
                    "ID", "Message", "Date", "Read");
            System.out.println("---------------------------------------------------------------------------------");

            for (Notification notification : notifications) {
                System.out.printf("%-5d %-50s %-20s %-7s\n",
                        notification.getId(),
                        truncateString(notification.getMessage(), 49),
                        notification.getSentAt(),
                        notification.isReadFlag() ? "Yes" : "No");
            }

            // Mark all as read
            System.out.print("\nMark all notifications as read? (y/n): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("y")) {
                int count = notificationService.markAllAsRead(currentUser.getId());
                System.out.println(count + " notification(s) marked as read.");
            }
        } catch (Exception e) {
            System.out.println("Error viewing notifications: " + e.getMessage());
            logger.error("Error viewing notifications: {}", e.getMessage(), e);
        }
    }

    /**
     * Check for unread notifications
     */
    private void checkForNotifications() {
        try {
            List<Notification> unread = notificationService.getUnreadNotificationsForUser(currentUser.getId());
            if (!unread.isEmpty()) {
                System.out.println(
                        "\n[!] You have " + unread.size() + " unread notification(s). View them from the menu.");
            }
        } catch (Exception e) {
            logger.error("Error checking notifications: {}", e.getMessage(), e);
        }
    }

    /*
     * Admin operations methods
     */

    /**
     * Manage books (admin)
     */
    private void manageBooks() {
        System.out.println("\n--- Manage Books ---");
        System.out.println("1. Add New Book");
        System.out.println("2. Edit Book");
        System.out.println("3. Delete Book");
        System.out.println("4. List All Books");
        System.out.println("0. Back to Admin Menu");
        System.out.print("Enter choice: ");

        int choice = readIntInput();
        switch (choice) {
            case 1:
                addBook();
                break;
            case 2:
                editBook();
                break;
            case 3:
                deleteBook();
                break;
            case 4:
                listAllBooks();
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Add a new book (admin)
     */
    private void addBook() {
        System.out.println("\n--- Add New Book ---");
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();

        // Get categories
        List<Category> categories = bookService.getAllCategories();
        if (!categories.isEmpty()) {
            System.out.println("\n--- Available Categories ---");
            System.out.printf("%-5s %-30s\n", "ID", "Name");
            System.out.println("--------------------------------------");

            for (Category category : categories) {
                System.out.printf("%-5d %-30s\n", category.getId(), category.getName());
            }
            System.out.println("0. No Category");
        } else {
            System.out.println("No categories available. You can add one from the Manage Categories menu.");
        }

        System.out.print("Category ID (0 for none): ");
        int categoryId = readIntInput();

        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        System.out.print("Shelf Location: ");
        String shelfLocation = scanner.nextLine().trim();
        System.out.print("Total Copies: ");
        int totalCopies = readIntInput();

        try {
            Book book = bookService.addBook(title, author, categoryId, totalCopies, isbn, shelfLocation);
            System.out.println("Book added successfully! ID: " + book.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding book: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error adding book: " + e.getMessage());
            logger.error("Error adding book: {}", e.getMessage(), e);
        }
    }

    /**
     * Edit a book (admin)
     */
    private void editBook() {
        System.out.println("\n--- Edit Book ---");
        System.out.print("Enter Book ID to edit: ");
        int bookId = readIntInput();

        try {
            Book book = bookService.getBookById(bookId);
            if (book == null) {
                System.out.println("Book not found. Please check the ID.");
                return;
            }

            System.out.println("Editing Book: " + book.getTitle());
            System.out.println("Leave fields empty to keep current values.");

            System.out.print("Title [" + book.getTitle() + "]: ");
            String title = scanner.nextLine().trim();
            title = title.isEmpty() ? book.getTitle() : title;

            System.out.print("Author [" + book.getAuthor() + "]: ");
            String author = scanner.nextLine().trim();
            author = author.isEmpty() ? book.getAuthor() : author;

            // Get categories
            List<Category> categories = bookService.getAllCategories();
            if (!categories.isEmpty()) {
                System.out.println("\n--- Available Categories ---");
                System.out.printf("%-5s %-30s\n", "ID", "Name");
                System.out.println("--------------------------------------");

                for (Category category : categories) {
                    System.out.printf("%-5d %-30s\n", category.getId(), category.getName());
                }
                System.out.println("0. No Category");
            }

            System.out.print(
                    "Category ID [" + (book.getCategory() != null ? book.getCategory().getId() : "None") + "]: ");
            String categoryInput = scanner.nextLine().trim();
            int categoryId = categoryInput.isEmpty() ? (book.getCategory() != null ? book.getCategory().getId() : 0)
                    : Integer.parseInt(categoryInput);

            System.out.print("ISBN [" + (book.getIsbn() != null ? book.getIsbn() : "N/A") + "]: ");
            String isbn = scanner.nextLine().trim();
            isbn = isbn.isEmpty() ? book.getIsbn() : isbn;

            System.out.print(
                    "Shelf Location [" + (book.getShelfLocation() != null ? book.getShelfLocation() : "N/A") + "]: ");
            String shelfLocation = scanner.nextLine().trim();
            shelfLocation = shelfLocation.isEmpty() ? book.getShelfLocation() : shelfLocation;

            System.out.print("Total Copies [" + book.getTotalCopies() + "]: ");
            String totalCopiesInput = scanner.nextLine().trim();
            int totalCopies = totalCopiesInput.isEmpty() ? book.getTotalCopies() : Integer.parseInt(totalCopiesInput);

            System.out.print("Available Copies [" + book.getAvailableCopies() + "]: ");
            String availableCopiesInput = scanner.nextLine().trim();
            int availableCopies = availableCopiesInput.isEmpty() ? book.getAvailableCopies()
                    : Integer.parseInt(availableCopiesInput);

            boolean updated = bookService.updateBook(bookId, title, author, categoryId, totalCopies, availableCopies,
                    isbn, shelfLocation);
            if (updated) {
                System.out.println("Book updated successfully!");
            } else {
                System.out.println("Failed to update the book. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Please try again.");
        } catch (Exception e) {
            System.out.println("Error updating book: " + e.getMessage());
            logger.error("Error updating book: {}", e.getMessage(), e);
        }
    }

    /**
     * Delete a book (admin)
     */
    private void deleteBook() {
        System.out.println("\n--- Delete Book ---");
        System.out.print("Enter Book ID to delete: ");
        int bookId = readIntInput();

        try {
            Book book = bookService.getBookById(bookId);
            if (book == null) {
                System.out.println("Book not found. Please check the ID.");
                return;
            }

            System.out.println("Book to delete: " + book.getTitle() + " by " + book.getAuthor());
            System.out.print("Are you sure you want to delete this book? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (!confirm.equals("y")) {
                System.out.println("Delete operation cancelled.");
                return;
            }

            boolean deleted = bookService.deleteBook(bookId);
            if (deleted) {
                System.out.println("Book deleted successfully!");
            } else {
                System.out.println("Failed to delete the book. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error deleting book: " + e.getMessage());
            logger.error("Error deleting book: {}", e.getMessage(), e);
        }
    }

    /**
     * List all books (admin)
     */
    private void listAllBooks() {
        try {
            List<Book> books = bookService.getAllBooks();
            if (books.isEmpty()) {
                System.out.println("No books found in the system.");
            } else {
                displayBookList(books);
            }
        } catch (Exception e) {
            System.out.println("Error listing books: " + e.getMessage());
            logger.error("Error listing books: {}", e.getMessage(), e);
        }
    }

    /**
     * Manage categories (admin)
     */
    private void manageCategories() {
        System.out.println("\n--- Manage Categories ---");
        System.out.println("1. Add New Category");
        System.out.println("2. Delete Category");
        System.out.println("3. List All Categories");
        System.out.println("0. Back to Admin Menu");
        System.out.print("Enter choice: ");

        int choice = readIntInput();
        switch (choice) {
            case 1:
                addCategory();
                break;
            case 2:
                deleteCategory();
                break;
            case 3:
                listAllCategories();
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * Add a new category (admin)
     */
    private void addCategory() {
        System.out.println("\n--- Add New Category ---");
        System.out.print("Category Name: ");
        String name = scanner.nextLine().trim();

        try {
            Category category = bookService.addCategory(name);
            System.out.println("Category added successfully! ID: " + category.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding category: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error adding category: " + e.getMessage());
            logger.error("Error adding category: {}", e.getMessage(), e);
        }
    }

    /**
     * Delete a category (admin)
     */
    private void deleteCategory() {
        System.out.println("\n--- Delete Category ---");
        System.out.print("Enter Category ID to delete: ");
        int categoryId = readIntInput();

        try {
            Category category = bookService.getCategoryById(categoryId);
            if (category == null) {
                System.out.println("Category not found. Please check the ID.");
                return;
            }

            System.out.println("Category to delete: " + category.getName());
            System.out.println("Warning: This will remove the category from all books, but won't delete the books.");
            System.out.print("Are you sure you want to delete this category? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (!confirm.equals("y")) {
                System.out.println("Delete operation cancelled.");
                return;
            }

            boolean deleted = bookService.deleteCategory(categoryId);
            if (deleted) {
                System.out.println("Category deleted successfully!");
            } else {
                System.out.println("Failed to delete the category. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error deleting category: " + e.getMessage());
            logger.error("Error deleting category: {}", e.getMessage(), e);
        }
    }

    /**
     * List all categories (admin)
     */
    private void listAllCategories() {
        try {
            List<Category> categories = bookService.getAllCategories();

            if (categories.isEmpty()) {
                System.out.println("No categories found.");
                return;
            }

            System.out.println("\n--- Categories ---");
            System.out.printf("%-5s %-30s\n", "ID", "Name");
            System.out.println("--------------------------------------");

            for (Category category : categories) {
                System.out.printf("%-5d %-30s\n", category.getId(), category.getName());
            }
        } catch (Exception e) {
            System.out.println("Error listing categories: " + e.getMessage());
            logger.error("Error listing categories: {}", e.getMessage(), e);
        }
    }

    /**
     * Manage users (admin)
     */
    private void manageUsers() {
        System.out.println("\n--- Manage Users ---");
        System.out.println("1. List All Users");
        System.out.println("2. Change User Role");
        System.out.println("3. Delete User");
        System.out.println("0. Back to Admin Menu");
        System.out.print("Enter choice: ");

        int choice = readIntInput();
        switch (choice) {
            case 1:
                listAllUsers();
                break;
            case 2:
                changeUserRole();
                break;
            case 3:
                deleteUser();
                break;
            case 0:
                return;
            default:
                System.out.println("Invalid choice. Please try again.");
        }
    }

    /**
     * List all users (admin)
     */
    private void listAllUsers() {
        try {
            List<User> users = userService.getAllUsers();

            if (users.isEmpty()) {
                System.out.println("No users found.");
                return;
            }

            System.out.println("\n--- Users ---");
            System.out.printf("%-5s %-20s %-10s %-20s\n", "ID", "Username", "Role", "Created At");
            System.out.println("--------------------------------------------------------");

            for (User user : users) {
                System.out.printf("%-5d %-20s %-10s %-20s\n",
                        user.getId(),
                        user.getUsername(),
                        user.getRole(),
                        user.getCreatedAt());
            }
        } catch (Exception e) {
            System.out.println("Error listing users: " + e.getMessage());
            logger.error("Error listing users: {}", e.getMessage(), e);
        }
    }

    /**
     * Change user role (admin)
     */
    private void changeUserRole() {
        System.out.println("\n--- Change User Role ---");
        System.out.print("Enter User ID: ");
        int userId = readIntInput();

        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                System.out.println("User not found. Please check the ID.");
                return;
            }

            if (user.getId() == currentUser.getId()) {
                System.out.println("You cannot change your own role.");
                return;
            }

            System.out.println("User: " + user.getUsername() + " (Current role: " + user.getRole() + ")");
            System.out.println("Available roles: USER, ADMIN");
            System.out.print("New role: ");
            String roleStr = scanner.nextLine().trim().toUpperCase();

            User.Role role;
            try {
                role = User.Role.valueOf(roleStr);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid role. Please enter USER or ADMIN.");
                return;
            }

            boolean updated = userService.updateUserRole(userId, role);
            if (updated) {
                System.out.println("User role updated successfully!");
            } else {
                System.out.println("Failed to update user role. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error changing user role: " + e.getMessage());
            logger.error("Error changing user role: {}", e.getMessage(), e);
        }
    }

    /**
     * Delete a user (admin)
     */
    private void deleteUser() {
        System.out.println("\n--- Delete User ---");
        System.out.print("Enter User ID to delete: ");
        int userId = readIntInput();

        try {
            User user = userService.getUserById(userId);
            if (user == null) {
                System.out.println("User not found. Please check the ID.");
                return;
            }

            if (user.getId() == currentUser.getId()) {
                System.out.println("You cannot delete your own account.");
                return;
            }

            System.out.println("User to delete: " + user.getUsername());
            System.out.println(
                    "Warning: This will also delete all borrow records, comments, and notifications for this user.");
            System.out.print("Are you sure you want to delete this user? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (!confirm.equals("y")) {
                System.out.println("Delete operation cancelled.");
                return;
            }

            boolean deleted = userService.deleteUser(userId);
            if (deleted) {
                System.out.println("User deleted successfully!");
            } else {
                System.out.println("Failed to delete the user. Please try again.");
            }
        } catch (Exception e) {
            System.out.println("Error deleting user: " + e.getMessage());
            logger.error("Error deleting user: {}", e.getMessage(), e);
        }
    }

    /**
     * Manage borrow requests (admin)
     */
    private void manageBorrowRequests() {
        try {
            List<BorrowRecord> pendingRequests = borrowService.getBorrowRecordsByStatus(BorrowRecord.Status.PENDING);

            if (pendingRequests.isEmpty()) {
                System.out.println("No pending borrow requests.");
                return;
            }

            System.out.println("\n--- Pending Borrow Requests ---");
            displayBorrowRecords(pendingRequests, true);

            System.out.print("\nEnter record ID to process (0 to cancel): ");
            int recordId = readIntInput();

            if (recordId == 0) {
                return;
            }

            boolean isValidRecord = pendingRequests.stream().anyMatch(r -> r.getId() == recordId);
            if (!isValidRecord) {
                System.out.println("Invalid record ID. Please try again.");
                return;
            }

            System.out.print("Approve this request? (y/n): ");
            String approve = scanner.nextLine().trim().toLowerCase();

            boolean processed = borrowService.processBorrowRequest(recordId, approve.equals("y"));
            if (processed) {
                System.out.println("Request " + (approve.equals("y") ? "approved" : "rejected") + " successfully!");
            } else {
                System.out.println("Failed to process the request. The book may no longer be available.");
            }
        } catch (Exception e) {
            System.out.println("Error managing borrow requests: " + e.getMessage());
            logger.error("Error managing borrow requests: {}", e.getMessage(), e);
        }
    }

    /**
     * View all borrowed books (admin)
     */
    private void viewAllBorrowedBooks() {
        try {
            List<BorrowRecord> borrowedRecords = borrowService.getBorrowRecordsByStatus(BorrowRecord.Status.BORROWED);
            List<BorrowRecord> overdueRecords = borrowService.getBorrowRecordsByStatus(BorrowRecord.Status.OVERDUE);

            List<BorrowRecord> allActiveRecords = new ArrayList<>();
            allActiveRecords.addAll(borrowedRecords);
            allActiveRecords.addAll(overdueRecords);

            if (allActiveRecords.isEmpty()) {
                System.out.println("No currently borrowed books.");
                return;
            }

            System.out.println("\n--- All Borrowed Books ---");
            displayBorrowRecords(allActiveRecords, true);
        } catch (Exception e) {
            System.out.println("Error viewing borrowed books: " + e.getMessage());
            logger.error("Error viewing borrowed books: {}", e.getMessage(), e);
        }
    }

    /**
     * Check for overdue books (admin)
     */
    private void checkOverdueBooks() {
        try {
            int count = borrowService.checkAndUpdateOverdueBooks();
            System.out.println(count + " book(s) marked as overdue and notifications sent.");

            // Display overdue books
            List<BorrowRecord> overdueRecords = borrowService.getBorrowRecordsByStatus(BorrowRecord.Status.OVERDUE);

            if (overdueRecords.isEmpty()) {
                System.out.println("No overdue books at the moment.");
                return;
            }

            System.out.println("\n--- Overdue Books ---");
            displayBorrowRecords(overdueRecords, true);
        } catch (Exception e) {
            System.out.println("Error checking overdue books: " + e.getMessage());
            logger.error("Error checking overdue books: {}", e.getMessage(), e);
        }
    }

    /**
     * View all comments (admin)
     */
    private void viewAllComments() {
        try {
            List<Comment> comments = commentService.getAllComments();

            if (comments.isEmpty()) {
                System.out.println("No comments found.");
                return;
            }

            System.out.println("\n--- All Comments ---");
            System.out.printf("%-5s %-15s %-30s %-20s %-30s\n",
                    "ID", "User", "Book Title", "Date", "Comment");
            System.out.println("-----------------------------------------------------------------------------------");

            for (Comment comment : comments) {
                System.out.printf("%-5d %-15s %-30s %-20s %-30s\n",
                        comment.getId(),
                        comment.getUser().getUsername(),
                        truncateString(comment.getBook().getTitle(), 29),
                        comment.getCreatedAt(),
                        truncateString(comment.getContent(), 29));
            }

            System.out.print("\nDelete a comment? (y/n): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("y")) {
                System.out.print("Enter comment ID to delete: ");
                int commentId = readIntInput();

                boolean isValidComment = comments.stream().anyMatch(c -> c.getId() == commentId);
                if (!isValidComment) {
                    System.out.println("Invalid comment ID. Please try again.");
                    return;
                }

                boolean deleted = commentService.deleteComment(commentId, currentUser.getId(), true);
                if (deleted) {
                    System.out.println("Comment deleted successfully!");
                } else {
                    System.out.println("Failed to delete comment. Please try again.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error viewing comments: " + e.getMessage());
            logger.error("Error viewing comments: {}", e.getMessage(), e);
        }
    }

    /*
     * Utility methods
     */

    /**
     * Read an integer input from console
     */
    private int readIntInput() {
        try {
            String input = scanner.nextLine().trim();
            return input.isEmpty() ? 0 : Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Truncate a string if it's longer than the given length
     */
    private String truncateString(String str, int length) {
        if (str == null) {
            return "";
        }

        if (str.length() <= length) {
            return str;
        }

        return str.substring(0, length - 3) + "...";
    }

    /**
     * Exit the application
     */
    private void exitApplication() {
        System.out.println("\nThank you for using the Library Management System. Goodbye!");
        System.exit(0);
    }

    /**
     * Utility methods for pretty formatting
     */

    /**
     * Print a decorated header
     */
    private void printHeader(String title) {
        String line = "=".repeat(title.length() + 8);
        System.out.println("+" + line + "+");
        System.out.println("|   " + title + "   |");
        System.out.println("+" + line + "+");
    }

    /**
     * Print a menu option
     */
    private void printMenuOption(int number, String description) {
        System.out.println(" " + number + " -> " + description);
    }

    /**
     * Print an exit option
     */
    private void printExitOption(int number, String description) {
        System.out.println(" " + number + " -> " + description);
    }

    /**
     * Print a divider line
     */
    private void printDivider() {
        System.out.println("-".repeat(50));
    }

    /**
     * Print an input prompt
     */
    private void printPrompt(String message) {
        System.out.print("> " + message + " ");
    }

    /**
     * Print a success message
     */
    private void printSuccess(String message) {
        System.out.println("✓ " + message);
    }

    /**
     * Print an error message
     */
    private void printError(String message) {
        System.out.println("✗ " + message);
    }

    /**
     * Print a warning message
     */
    private void printWarning(String message) {
        System.out.println("⚠ " + message);
    }

    /**
     * Print an info message
     */
    private void printInfo(String message) {
        System.out.println("ℹ " + message);
    }

    /**
     * Print a notification message
     */
    private void printNotification(String message) {
        System.out.println("! " + message);
    }
}