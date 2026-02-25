package com.library.service;

import com.library.dao.BookDao;
import com.library.dao.BorrowRecordDao;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service class for borrowing operations, containing business logic
 */
public class BorrowService {
    private static final Logger logger = LoggerFactory.getLogger(BorrowService.class);
    private static final int DEFAULT_BORROW_DAYS = 14; // 2 weeks
    private static final int DEFAULT_EXTENSION_DAYS = 7; // 1 week

    private final BorrowRecordDao borrowRecordDao;
    private final BookDao bookDao;
    private final NotificationService notificationService;

    public BorrowService() {
        this.borrowRecordDao = new BorrowRecordDao();
        this.bookDao = new BookDao();
        this.notificationService = new NotificationService();
    }

    public BorrowRecord requestToBorrow(int userId, int bookId) {
        Book book = bookDao.findById(bookId);
        User user = new User();
        user.setId(userId);

        // Check if book exists and is available
        if (book == null) {
            logger.info("Borrow request failed: Book not found with ID: {}", bookId);
            return null;
        }

        if (book.getAvailableCopies() <= 0) {
            logger.info("Borrow request failed: No available copies for book: {}", book.getTitle());
            return null;
        }

        // Check if user already has an active borrow for this book
        if (borrowRecordDao.isBookBorrowedByUser(userId, bookId)) {
            logger.info("Borrow request failed: User already has borrowed or requested this book");
            return null;
        }

        // Create the borrow record
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUser(user);
        borrowRecord.setBook(book);
        borrowRecord.setBorrowDate(LocalDate.now());
        borrowRecord.setDueDate(LocalDate.now().plusDays(DEFAULT_BORROW_DAYS));
        borrowRecord.setStatus(BorrowRecord.Status.PENDING);

        BorrowRecord createdRecord = borrowRecordDao.createBorrowRecord(borrowRecord);
        if (createdRecord != null) {
            logger.info("Borrow request created for user ID: {} and book: {}", userId, book.getTitle());
        } else {
            logger.error("Failed to create borrow request for user ID: {} and book: {}", userId, book.getTitle());
        }

        return createdRecord;
    }

    public boolean processBorrowRequest(int recordId, boolean approved) {
        BorrowRecord record = borrowRecordDao.findById(recordId);

        if (record == null || record.getStatus() != BorrowRecord.Status.PENDING) {
            logger.info("Process request failed: Record not found or not in PENDING status");
            return false;
        }

        if (approved) {
            // Check if book is still available
            Book book = record.getBook();
            if (book.getAvailableCopies() <= 0) {
                logger.info("Approval failed: No available copies for book: {}", book.getTitle());
                record.setStatus(BorrowRecord.Status.REJECTED);
                borrowRecordDao.updateBorrowRecord(record);

                // Notify user of rejection
                notificationService.sendNotification(
                        record.getUser().getId(),
                        "Your request to borrow '" + book.getTitle() + "' was rejected: No copies available.");

                return false;
            }

            // Update book's available copies
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookDao.updateBook(book);

            // Update record status to BORROWED
            record.setStatus(BorrowRecord.Status.BORROWED);
            record.setBorrowDate(LocalDate.now()); // Reset borrow date to today
            record.setDueDate(LocalDate.now().plusDays(DEFAULT_BORROW_DAYS)); // Reset due date

            // Notify user of approval
            notificationService.sendNotification(
                    record.getUser().getId(),
                    "Your request to borrow '" + book.getTitle() + "' was approved. Due date: " + record.getDueDate());
        } else {
            // Reject the request
            record.setStatus(BorrowRecord.Status.REJECTED);

            // Notify user of rejection
            notificationService.sendNotification(
                    record.getUser().getId(),
                    "Your request to borrow '" + record.getBook().getTitle() + "' was rejected.");
        }

        boolean updated = borrowRecordDao.updateBorrowRecord(record);
        if (updated) {
            logger.info("Borrow request {} for book: {}",
                    approved ? "approved" : "rejected",
                    record.getBook().getTitle());
        } else {
            logger.error("Failed to process borrow request for book: {}", record.getBook().getTitle());
        }

        return updated;
    }

    public boolean returnBook(int recordId) {
        BorrowRecord record = borrowRecordDao.findById(recordId);

        if (record == null || (record.getStatus() != BorrowRecord.Status.BORROWED &&
                record.getStatus() != BorrowRecord.Status.OVERDUE)) {
            logger.info("Return failed: Record not found or not in a borrowable status");
            return false;
        }

        // Update the book's available copies
        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookDao.updateBook(book);

        // Update the borrow record
        record.setReturnDate(LocalDate.now());
        record.setStatus(BorrowRecord.Status.RETURNED);

        boolean updated = borrowRecordDao.updateBorrowRecord(record);
        if (updated) {
            logger.info("Book returned: {} by user ID: {}", book.getTitle(), record.getUser().getId());

            // Calculate days overdue, if any
            long daysOverdue = 0;
            if (LocalDate.now().isAfter(record.getDueDate())) {
                daysOverdue = ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now());
            }

            // Send notification
            String message = "Thank you for returning '" + book.getTitle() + "'.";
            if (daysOverdue > 0) {
                message += " This book was returned " + daysOverdue + " days late.";
            }

            notificationService.sendNotification(record.getUser().getId(), message);
        } else {
            logger.error("Failed to update return status for book: {}", book.getTitle());
        }

        return updated;
    }

    public boolean extendDueDate(int recordId) {
        BorrowRecord record = borrowRecordDao.findById(recordId);

        if (record == null || record.getStatus() != BorrowRecord.Status.BORROWED) {
            logger.info("Extension failed: Record not found or not in BORROWED status");
            return false;
        }

        // Check if already overdue
        if (LocalDate.now().isAfter(record.getDueDate())) {
            logger.info("Extension failed: Book is already overdue");
            return false;
        }

        // Check if there are pending requests for this book
        List<BorrowRecord> pendingRequests = borrowRecordDao.findByBookId(record.getBook().getId());
        boolean hasPendingRequests = pendingRequests.stream()
                .anyMatch(r -> r.getId() != recordId && r.getStatus() == BorrowRecord.Status.PENDING);

        if (hasPendingRequests) {
            logger.info("Extension failed: There are pending requests for this book");
            return false;
        }

        // Extend the due date
        record.setDueDate(record.getDueDate().plusDays(DEFAULT_EXTENSION_DAYS));

        boolean updated = borrowRecordDao.updateBorrowRecord(record);
        if (updated) {
            logger.info("Due date extended for book: {} to {}",
                    record.getBook().getTitle(), record.getDueDate());

            // Notify user of extension
            notificationService.sendNotification(
                    record.getUser().getId(),
                    "The due date for '" + record.getBook().getTitle() +
                            "' has been extended to " + record.getDueDate());
        } else {
            logger.error("Failed to extend due date for book: {}", record.getBook().getTitle());
        }

        return updated;
    }

    public int checkAndUpdateOverdueBooks() {
        List<BorrowRecord> overdueRecords = borrowRecordDao.findOverdueRecords();
        int count = 0;

        for (BorrowRecord record : overdueRecords) {
            record.setStatus(BorrowRecord.Status.OVERDUE);
            boolean updated = borrowRecordDao.updateBorrowRecord(record);

            if (updated) {
                count++;
                logger.info("Marked book as overdue: {} for user ID: {}",
                        record.getBook().getTitle(), record.getUser().getId());

                // Notify user of overdue book
                notificationService.sendNotification(
                        record.getUser().getId(),
                        "The book '" + record.getBook().getTitle() +
                                "' is overdue. Please return it as soon as possible. Due date was: "
                                + record.getDueDate());
            }
        }

        return count;
    }

    public List<BorrowRecord> getBorrowRecordsByUser(int userId) {
        return borrowRecordDao.findByUserId(userId);
    }

    public List<BorrowRecord> getBorrowRecordsByBook(int bookId) {
        return borrowRecordDao.findByBookId(bookId);
    }

    public List<BorrowRecord> getBorrowRecordsByStatus(BorrowRecord.Status status) {
        return borrowRecordDao.findByStatus(status);
    }

    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordDao.findAll();
    }
}