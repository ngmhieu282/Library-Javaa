-- Sample data for the Library Management System

-- Insert categories
INSERT INTO categories (name) VALUES ('Fiction');
INSERT INTO categories (name) VALUES ('Science Fiction');
INSERT INTO categories (name) VALUES ('Mystery');
INSERT INTO categories (name) VALUES ('Non-Fiction');
INSERT INTO categories (name) VALUES ('Biography');

-- Insert sample books
-- Fiction books
INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('To Kill a Mockingbird', 'Harper Lee', 1, '978-0061120084', 'A1', 5, 4);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Pride and Prejudice', 'Jane Austen', 1, '978-0141439518', 'A2', 3, 3);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('The Great Gatsby', 'F. Scott Fitzgerald', 1, '978-0743273565', 'A3', 4, 4);

-- Science Fiction books
INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('The Hobbit', 'J.R.R. Tolkien', 2, '978-0547928227', 'B1', 6, 6);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Dune', 'Frank Herbert', 2, '978-0441172719', 'B2', 3, 3);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('The Hunger Games', 'Suzanne Collins', 2, '978-0439023481', 'B3', 7, 7);

-- Mystery books
INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('The Da Vinci Code', 'Dan Brown', 3, '978-0307474278', 'C1', 4, 4);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Sherlock Holmes: The Complete Novels', 'Arthur Conan Doyle', 3, '978-0553328257', 'C2', 2, 2);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Gone Girl', 'Gillian Flynn', 3, '978-0307588371', 'C3', 5, 5);

-- Non-Fiction books
INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('A Brief History of Time', 'Stephen Hawking', 4, '978-0553380163', 'D1', 3, 3);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Sapiens: A Brief History of Humankind', 'Yuval Noah Harari', 4, '978-0062316097', 'D2', 4, 4);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Thinking, Fast and Slow', 'Daniel Kahneman', 4, '978-0374533557', 'D3', 3, 3);

-- Biography books
INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('The Diary of a Young Girl', 'Anne Frank', 5, '978-0553577129', 'E1', 4, 4);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Becoming', 'Michelle Obama', 5, '978-1524763138', 'E2', 5, 5);

INSERT INTO books (title, author, category_id, isbn, shelf_location, total_copies, available_copies) 
VALUES ('Steve Jobs', 'Walter Isaacson', 5, '978-1451648539', 'E3', 3, 3);

-- Insert a sample regular user (username: user1, password: password123)
INSERT INTO users (username, password_hash, security_question, security_answer, role)
VALUES ('user1', 'password123', 'What is your favorite color?', 'blue', 'USER');

-- Insert a sample borrow record where user1 has borrowed "To Kill a Mockingbird"
INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, status)
VALUES (
    (SELECT id FROM users WHERE username = 'user1'),
    (SELECT id FROM books WHERE title = 'To Kill a Mockingbird'),
    date('now', '-7 days'),
    date('now', '+7 days'),
    'BORROWED'
);

-- Update the available copies for the borrowed book
UPDATE books SET available_copies = available_copies - 1 WHERE title = 'To Kill a Mockingbird';

-- Insert sample comments on books from the admin user
INSERT INTO comments (user_id, book_id, content, created_at)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM books WHERE title = 'To Kill a Mockingbird'),
    'A powerful exploration of racial injustice and moral growth. Highly recommended for all readers.',
    datetime('now', '-14 days')
);

INSERT INTO comments (user_id, book_id, content, created_at)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM books WHERE title = 'Sapiens: A Brief History of Humankind'),
    'Thought-provoking and enlightening. Challenges many of our assumptions about human history.',
    datetime('now', '-10 days')
);

INSERT INTO comments (user_id, book_id, content, created_at)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM books WHERE title = 'The Hobbit'),
    'An excellent fantasy adventure that stands the test of time. Perfect for readers of all ages.',
    datetime('now', '-7 days')
);