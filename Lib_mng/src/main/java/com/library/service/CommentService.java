package com.library.service;

import com.library.dao.CommentDao;
import com.library.model.Book;
import com.library.model.Comment;
import com.library.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for Comment operations
 */
public class CommentService {
    private static final Logger logger = LoggerFactory.getLogger(CommentService.class);
    private final CommentDao commentDao;

    public CommentService() {
        this.commentDao = new CommentDao();
    }

    /**
     * Add a comment to a book
     * 
     * @param userId  the user ID
     * @param bookId  the book ID
     * @param content the comment content
     * @return the created comment
     * @throws IllegalArgumentException if validation fails
     */
    public Comment addComment(int userId, int bookId, String content) {
        if (content == null || content.trim().isEmpty()) {
            logger.error("Cannot add empty comment");
            throw new IllegalArgumentException("Comment content cannot be empty");
        }

        // Create user and book objects with IDs
        User user = new User();
        user.setId(userId);

        Book book = new Book();
        book.setId(bookId);

        // Create the comment
        Comment comment = new Comment();
        comment.setUser(user);
        comment.setBook(book);
        comment.setContent(content);
        comment.setCreatedAt(LocalDateTime.now());

        Comment createdComment = commentDao.createComment(comment);
        if (createdComment != null) {
            logger.info("Comment added by user ID {} to book ID {}", userId, bookId);
        } else {
            logger.error("Failed to add comment by user ID {} to book ID {}", userId, bookId);
        }

        return createdComment;
    }

    /**
     * Update a comment
     * 
     * @param commentId the comment ID
     * @param content   the new content
     * @param userId    the user ID (for permission check)
     * @return true if updated, false otherwise
     */
    public boolean updateComment(int commentId, String content, int userId) {
        if (content == null || content.trim().isEmpty()) {
            logger.error("Cannot update with empty comment");
            throw new IllegalArgumentException("Comment content cannot be empty");
        }

        Comment comment = commentDao.findById(commentId);

        if (comment == null) {
            logger.info("Update failed: Comment not found with ID: {}", commentId);
            return false;
        }

        // Check if the user is the owner of the comment
        if (comment.getUser().getId() != userId) {
            logger.info("Update failed: User ID {} is not the owner of comment ID {}", userId, commentId);
            return false;
        }

        comment.setContent(content);

        boolean updated = commentDao.updateComment(comment.getId(), comment.getContent(), comment.getUser().getId());
        if (updated) {
            logger.info("Comment ID {} updated by user ID {}", commentId, userId);
        } else {
            logger.error("Failed to update comment ID {} by user ID {}", commentId, userId);
        }

        return updated;
    }

    /**
     * Delete a comment
     * 
     * @param commentId the comment ID
     * @param userId    the user ID (for permission check)
     * @param isAdmin   if the user is an admin (can delete any comment)
     * @return true if deleted, false otherwise
     */
    public boolean deleteComment(int commentId, int userId, boolean isAdmin) {
        Comment comment = commentDao.findById(commentId);

        if (comment == null) {
            logger.info("Delete failed: Comment not found with ID: {}", commentId);
            return false;
        }

        // Check if the user is the owner of the comment or an admin
        if (!isAdmin && comment.getUser().getId() != userId) {
            logger.info("Delete failed: User ID {} is not the owner of comment ID {} and not an admin", userId,
                    commentId);
            return false;
        }

        boolean deleted = commentDao.deleteComment(commentId, userId, isAdmin);
        if (deleted) {
            logger.info("Comment ID {} deleted by user ID {}", commentId, userId);
        } else {
            logger.error("Failed to delete comment ID {} by user ID {}", commentId, userId);
        }

        return deleted;
    }

    /**
     * Get comments for a book
     * 
     * @param bookId the book ID
     * @return list of comments for the book
     */
    public List<Comment> getCommentsForBook(int bookId) {
        return commentDao.findByBookId(bookId);
    }

    /**
     * Get comments by a user
     * 
     * @param userId the user ID
     * @return list of comments by the user
     */
    public List<Comment> getCommentsByUser(int userId) {
        return commentDao.findByUserId(userId);
    }

    /**
     * Get a comment by ID
     * 
     * @param commentId the comment ID
     * @return the comment or null if not found
     */
    public Comment getCommentById(int commentId) {
        return commentDao.findById(commentId);
    }

    /**
     * Get all comments
     * 
     * @return list of all comments
     */
    public List<Comment> getAllComments() {
        return commentDao.findAll();
    }
}