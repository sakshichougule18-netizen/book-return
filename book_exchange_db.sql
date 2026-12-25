-- ============================================================================
-- Used Book Exchange Portal - MySQL 8 Database Schema & Sample Data
-- Database: book_exchange_db
-- ============================================================================

CREATE DATABASE IF NOT EXISTS book_exchange_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE book_exchange_db;

-- ----------------------------------------------------------------------------
-- 1. Users Table (Students & Admins)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL DEFAULT 'STUDENT',
    department VARCHAR(100) NOT NULL DEFAULT 'General',
    semester INT NOT NULL DEFAULT 1,
    phone VARCHAR(30) DEFAULT '',
    bio VARCHAR(500) DEFAULT '',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_role (role),
    INDEX idx_users_active (is_active)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Books Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(150) NOT NULL,
    subject VARCHAR(150) NOT NULL,
    category VARCHAR(100) NOT NULL,
    semester INT NOT NULL,
    book_condition ENUM('NEW', 'LIKE_NEW', 'GOOD', 'FAIR') NOT NULL DEFAULT 'GOOD',
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    exchange_preference VARCHAR(200) NOT NULL DEFAULT 'Open to book swap or purchase',
    description TEXT NOT NULL,
    image_path VARCHAR(300) NOT NULL DEFAULT '/uploads/books/default-cover.svg',
    status ENUM('AVAILABLE', 'RESERVED', 'EXCHANGED') NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_books_owner
        FOREIGN KEY (owner_id) REFERENCES users(id)
        ON DELETE CASCADE,
    INDEX idx_books_status (status),
    INDEX idx_books_category (category),
    INDEX idx_books_semester (semester),
    INDEX idx_books_condition (book_condition),
    INDEX idx_books_owner (owner_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Exchange Requests Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS exchange_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    requester_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    offered_book_title VARCHAR(200) DEFAULT '',
    message VARCHAR(600) NOT NULL DEFAULT '',
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    response_note VARCHAR(400) DEFAULT '',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_requests_book
        FOREIGN KEY (book_id) REFERENCES books(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_requests_requester
        FOREIGN KEY (requester_id) REFERENCES users(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_requests_owner
        FOREIGN KEY (owner_id) REFERENCES users(id)
        ON DELETE CASCADE,
    INDEX idx_requests_book (book_id),
    INDEX idx_requests_requester (requester_id),
    INDEX idx_requests_owner (owner_id),
    INDEX idx_requests_status (status)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Notifications Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(500) NOT NULL,
    type VARCHAR(50) NOT NULL DEFAULT 'INFO',
    link_url VARCHAR(255) DEFAULT '/dashboard.html',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read),
    INDEX idx_notifications_created (created_at)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Sample Seed Data (Idempotent)
-- Demo Passwords:
--   Admin   : admin@college.edu  / Admin@123
--   Student1: aarav@college.edu  / Student@123
--   Student2: priya@college.edu  / Student@123
--   Student3: rohan@college.edu  / Student@123
-- ----------------------------------------------------------------------------
INSERT IGNORE INTO users (id, full_name, email, password_hash, role, department, semester, phone, bio, is_active) VALUES
(1, 'Campus Administrator', 'admin@college.edu', '100000:x+SQGJoKYuuCpKle8ppZ3Q==:AUoQYbXg2waTvKAQ3loAqy6g4zVkXFYrf3EweCr8yjE=', 'ADMIN', 'Administration', 1, '9800000000', 'Portal moderator keeping campus book exchanges smooth and safe.', TRUE),
(2, 'Aarav Sharma', 'aarav@college.edu', '100000:T2uqq3Ko/I9mxOVmpuISzg==:Qn3YWTTRAG9IZVs30MI6UPrvEXjM8jqZQUSvbxFweyQ=', 'STUDENT', 'Computer Science', 5, '9876501001', 'CS undergrad happy to swap algorithms and systems textbooks.', TRUE),
(3, 'Priya Nair', 'priya@college.edu', '100000:5lSjKMWCYg2rYrjxCf+NrA==:Sr+vM7UhPyj26YuYwREbAXW0QlnEhSOjBTNeGvhL6As=', 'STUDENT', 'Electronics & Comm.', 4, '9876501002', 'Looking for embedded systems and signal processing references.', TRUE),
(4, 'Rohan Verma', 'rohan@college.edu', '100000:Iv7+7/IEH3iyRMeiRFDw1Q==:3vGpYQDnyEng3KVF8qOWnerXAtdJ98nusyiOPVgcHjY=', 'STUDENT', 'Mechanical Eng.', 6, '9876501003', 'Senior year student clearing out pristine semester 1-5 books.', TRUE);

INSERT IGNORE INTO books (id, owner_id, title, author, subject, category, semester, book_condition, price, exchange_preference, description, image_path, status) VALUES
(1, 2, 'Introduction to Algorithms (CLRS)', 'Thomas H. Cormen, Charles E. Leiserson', 'Data Structures & Algorithms', 'Computer Science', 3, 'LIKE_NEW', 450.00, 'Swap for OS or DBMS textbook, or Rs. 450', 'Third edition hardcover in crisp condition. Minimal pencil notes in chapter 4, binding is rock solid. Essential for Sem 3 & interview prep.', '/uploads/books/clrs-algorithms.svg', 'AVAILABLE'),
(2, 2, 'Operating System Concepts', 'Abraham Silberschatz, Peter B. Galvin', 'Operating Systems', 'Computer Science', 4, 'GOOD', 320.00, 'Open to swap for Computer Networks', 'Ninth edition with clear diagrams and solved review exercises. Used carefully for one semester.', '/uploads/books/operating-systems.svg', 'AVAILABLE'),
(3, 3, 'Digital Design and Computer Architecture', 'David Money Harris, Sarah L. Harris', 'Digital Logic Design', 'Electronics', 3, 'NEW', 400.00, 'Swap for Signals & Systems or Rs. 400', 'Brand-new spare copy gifted by a senior. Zero highlights or folded corners.', '/uploads/books/digital-design.svg', 'AVAILABLE'),
(4, 3, 'Database System Concepts', 'Abraham Silberschatz, Henry F. Korth', 'Database Management Systems', 'Computer Science', 5, 'GOOD', 350.00, 'Exchange for Software Engineering book', 'Complete coverage of SQL, normalization, transactions, and indexing. Includes handwritten sticky-tab index.', '/uploads/books/database-systems.svg', 'AVAILABLE'),
(5, 4, 'Higher Engineering Mathematics', 'B.S. Grewal', 'Engineering Mathematics', 'Mathematics', 2, 'FAIR', 220.00, 'Free swap for any Sem 6 elective book', 'Classic problem bank for Sem 1 and Sem 2 calculus, Laplace transforms, and differential equations. Cover shows light wear, all pages intact.', '/uploads/books/engineering-math.svg', 'AVAILABLE'),
(6, 4, 'Engineering Mechanics: Statics & Dynamics', 'R.C. Hibbeler', 'Engineering Mechanics', 'Mechanical', 1, 'LIKE_NEW', 380.00, 'Open to purchase or Sem 6 CAD reference', 'SI Units edition with step-by-step free body diagrams. Very clean pages.', '/uploads/books/engineering-mechanics.svg', 'AVAILABLE'),
(7, 2, 'Clean Code: A Handbook of Agile Software Craftsmanship', 'Robert C. Martin', 'Software Engineering', 'Computer Science', 6, 'LIKE_NEW', 300.00, 'Swap for System Design or AI textbook', 'Great read for final-year projects and clean Java programming habits.', '/uploads/books/clean-code.svg', 'AVAILABLE'),
(8, 3, 'Signals and Systems', 'Alan V. Oppenheim, Alan S. Willsky', 'Signal Processing', 'Electronics', 4, 'GOOD', 340.00, 'Swap for Microprocessors or Rs. 340', 'Second edition with Fourier and Laplace transform reference sheets tucked inside.', '/uploads/books/signals-systems.svg', 'AVAILABLE'),
(9, 4, 'Principles of Management & Organizational Behavior', 'Stephen P. Robbins', 'Management Studies', 'Business & Humanities', 5, 'NEW', 260.00, 'Open to any programming or humanities swap', 'Bought for open elective course, barely opened. Great for MBA prep and humanities electives.', '/uploads/books/management-principles.svg', 'AVAILABLE'),
(10, 2, 'Discrete Mathematics and Its Applications', 'Kenneth H. Rosen', 'Discrete Mathematics', 'Mathematics', 2, 'GOOD', 290.00, 'Swap for Linear Algebra or Rs. 290', 'Seventh edition with logic, graph theory, and combinatorics problem sets.', '/uploads/books/discrete-math.svg', 'AVAILABLE');

INSERT IGNORE INTO exchange_requests (id, book_id, requester_id, owner_id, offered_book_title, message, status, response_note) VALUES
(1, 1, 3, 2, 'Database System Concepts', 'Hi Aarav! Would love to swap my DBMS copy for CLRS before midterms. Can meet near the library.', 'PENDING', ''),
(2, 5, 2, 4, 'Discrete Mathematics', 'Hey Rohan, I need Grewal for my younger brother. Happy to swap or pay Rs. 220!', 'PENDING', '');

INSERT IGNORE INTO notifications (id, user_id, title, message, type, link_url, is_read) VALUES
(1, 2, 'New Exchange Request', 'Priya Nair requested "Introduction to Algorithms (CLRS)" and offered "Database System Concepts".', 'REQUEST_RECEIVED', '/requests.html', FALSE),
(2, 4, 'New Exchange Request', 'Aarav Sharma requested "Higher Engineering Mathematics".', 'REQUEST_RECEIVED', '/requests.html', FALSE),
(3, 3, 'Welcome to BookBridge', 'Tip: List your previous semester textbooks so other students can swap with you.', 'INFO', '/add-book.html', TRUE);
