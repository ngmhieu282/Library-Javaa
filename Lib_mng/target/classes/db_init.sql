-- Database initialization for Library Management System

-- Drop tables if they exist
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS borrow_records;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- Create users table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    security_question VARCHAR(100),
    security_answer VARCHAR(100)
);

-- Create categories table
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Create books table
CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category_id INT,
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    isbn VARCHAR(20),
    shelf_location VARCHAR(50),
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Create borrow_records table
CREATE TABLE borrow_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
);

-- Create notifications table
CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_flag BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create comments table
CREATE TABLE comments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    user_id INT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert a default admin user with plain text password admin123
INSERT INTO users (username, password, role) VALUES 
('admin', 'admin123', 'ADMIN');

-- Insert sample regular user
INSERT INTO users (username, password, role, security_question, security_answer) VALUES 
('user1', 'password123', 'USER', 'What is your favorite color?', 'blue');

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

-- Insert a sample borrow record where user1 has borrowed "To Kill a Mockingbird"
INSERT INTO borrow_records (user_id, book_id, borrow_date, due_date, status)
VALUES (
    (SELECT id FROM users WHERE username = 'user1'),
    (SELECT id FROM books WHERE title = 'To Kill a Mockingbird'),
    DATE_SUB(CURDATE(), INTERVAL 7 DAY),
    DATE_ADD(CURDATE(), INTERVAL 7 DAY),
    'BORROWED'
);

-- Update the available copies for the borrowed book
UPDATE books SET available_copies = available_copies - 1 
WHERE id = (SELECT id FROM (SELECT id FROM books WHERE title = 'To Kill a Mockingbird') AS temp_table);

-- Insert sample comments on books from the admin user
INSERT INTO comments (user_id, book_id, content, created_at)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM books WHERE title = 'To Kill a Mockingbird'),
    'A powerful exploration of racial injustice and moral growth. Highly recommended for all readers.',
    DATE_SUB(NOW(), INTERVAL 14 DAY)
);

INSERT INTO comments (user_id, book_id, content, created_at)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM books WHERE title = 'Sapiens: A Brief History of Humankind'),
    'Thought-provoking and enlightening. Challenges many of our assumptions about human history.',
    DATE_SUB(NOW(), INTERVAL 10 DAY)
);

INSERT INTO comments (user_id, book_id, content, created_at)
VALUES (
    (SELECT id FROM users WHERE username = 'admin'),
    (SELECT id FROM books WHERE title = 'The Hobbit'),
    'An excellent fantasy adventure that stands the test of time. Perfect for readers of all ages.',
    DATE_SUB(NOW(), INTERVAL 7 DAY)
);