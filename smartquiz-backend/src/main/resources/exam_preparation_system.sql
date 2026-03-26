-- =====================================================
-- EXAM PREPARATION SYSTEM - COMPLETE DATABASE
-- Smart Quiz + PYQ + Syllabus + CO Matching
-- Run this file fully in MySQL Workbench
-- =====================================================

CREATE DATABASE IF NOT EXISTS exam_preparation_system;
USE exam_preparation_system;

-- =====================================================
-- 1. COURSE TABLE
-- Stores course names like BCA, MCA, B.Tech etc.
-- =====================================================
CREATE TABLE course (
    course_id   INT AUTO_INCREMENT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL UNIQUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================
-- 2. SUBJECT TABLE
-- Each subject belongs to a course
-- =====================================================
CREATE TABLE subject (
    subject_id   INT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(150) NOT NULL,
    subject_code VARCHAR(50)  NOT NULL UNIQUE,
    course_id    INT NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE (subject_name, course_id),

    FOREIGN KEY (course_id)
        REFERENCES course(course_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 3. USERS TABLE
-- Both students and admins stored here
-- =====================================================
CREATE TABLE users (
    user_id    INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       ENUM('student', 'admin') NOT NULL,
    course_id  INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (course_id)
        REFERENCES course(course_id)
        ON DELETE SET NULL
);

-- =====================================================
-- 4. SYLLABUS TABLE
-- Uploaded syllabus PDF per subject
-- =====================================================
CREATE TABLE syllabus (
    syllabus_id   INT AUTO_INCREMENT PRIMARY KEY,
    subject_id    INT NOT NULL UNIQUE,
    file_path     VARCHAR(255) NOT NULL,
    academic_year VARCHAR(20),
    uploaded_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (subject_id)
        REFERENCES subject(subject_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 5. SYLLABUS UNIT TABLE
-- Units extracted from syllabus OCR
-- e.g. Unit 1: Introduction to OS, Unit 2: Process Management
-- topics_text is raw text used for TF-IDF NLP matching
-- =====================================================
CREATE TABLE syllabus_unit (
    unit_id     INT AUTO_INCREMENT PRIMARY KEY,
    syllabus_id INT NOT NULL,
    unit_number INT NOT NULL,
    unit_title  VARCHAR(200) NOT NULL,
    topics_text TEXT,

    FOREIGN KEY (syllabus_id)
        REFERENCES syllabus(syllabus_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 6. COURSE OUTCOME TABLE
-- CO1, CO2, CO3... extracted from syllabus
-- e.g. CO1: Student will understand process scheduling
-- =====================================================
CREATE TABLE course_outcome (
    co_id        INT AUTO_INCREMENT PRIMARY KEY,
    syllabus_id  INT NOT NULL,
    co_code      VARCHAR(20) NOT NULL,
    co_statement TEXT NOT NULL,

    FOREIGN KEY (syllabus_id)
        REFERENCES syllabus(syllabus_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 7. TOPIC TABLE
-- Individual topics linked to syllabus units
-- frequency_count = how many times topic appeared in PYQs
-- =====================================================
CREATE TABLE topic (
    topic_id        INT AUTO_INCREMENT PRIMARY KEY,
    topic_name      VARCHAR(100) NOT NULL UNIQUE,
    frequency_count INT DEFAULT 0,
    unit_id         INT NULL,

    FOREIGN KEY (unit_id)
        REFERENCES syllabus_unit(unit_id)
        ON DELETE SET NULL
);

-- =====================================================
-- 8. QUESTION PAPER TABLE
-- Stores uploaded PYQ papers per subject + year + type
-- Fixed unique constraint: subject + year + exam_type
-- (allows MID-SEM and END-SEM in same year)
-- =====================================================
CREATE TABLE question_paper (
    paper_id             INT AUTO_INCREMENT PRIMARY KEY,
    subject_id           INT NOT NULL,
    syllabus_id          INT NULL,
    exam_year            INT NOT NULL,
    exam_type            VARCHAR(50),
    paper_pdf_path       VARCHAR(255),
    answer_key_pdf_path  VARCHAR(255),
    uploaded_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE (subject_id, exam_year, exam_type),

    FOREIGN KEY (subject_id)
        REFERENCES subject(subject_id)
        ON DELETE CASCADE,

    FOREIGN KEY (syllabus_id)
        REFERENCES syllabus(syllabus_id)
        ON DELETE SET NULL
);

-- =====================================================
-- 9. QUESTION TABLE
-- All questions extracted from PYQs via OCR
-- normalized_text = cleaned text for NLP comparison
-- frequency = how many papers this question appeared in
-- answer + explanation filled by admin
-- =====================================================
CREATE TABLE question (
    question_id     INT AUTO_INCREMENT PRIMARY KEY,
    subject_id      INT NOT NULL,
    question_text   TEXT NOT NULL,
    normalized_text TEXT,
    answer          TEXT,
    explanation     TEXT,
    frequency       INT     DEFAULT 1,
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

   UNIQUE (normalized_text(255))

    FOREIGN KEY (subject_id)
        REFERENCES subject(subject_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 10. QUESTION APPEARANCE TABLE
-- Tracks which question appeared in which paper
-- One question can appear in multiple papers (repetition)
-- =====================================================
CREATE TABLE question_appearance (
    appearance_id   INT AUTO_INCREMENT PRIMARY KEY,
    question_id     INT NOT NULL,
    paper_id        INT NOT NULL,
    question_number INT NOT NULL,

    UNIQUE (question_id, paper_id),

    FOREIGN KEY (question_id)
        REFERENCES question(question_id)
        ON DELETE CASCADE,

    FOREIGN KEY (paper_id)
        REFERENCES question_paper(paper_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 11. QUESTION-TOPIC MAPPING TABLE
-- Links questions to topics (many to many)
-- =====================================================
CREATE TABLE question_topic (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    question_id INT NOT NULL,
    topic_id    INT NOT NULL,

    UNIQUE (question_id, topic_id),

    FOREIGN KEY (question_id)
        REFERENCES question(question_id)
        ON DELETE CASCADE,

    FOREIGN KEY (topic_id)
        REFERENCES topic(topic_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 12. CO-QUESTION MAP TABLE (CORE NLP TABLE)
-- Stores TF-IDF cosine similarity result
-- similarity_score: 0.0 (no match) to 1.0 (perfect match)
-- Tells us: this question is most relevant to CO2 (score 0.87)
-- =====================================================
CREATE TABLE co_question_map (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    question_id      INT NOT NULL,
    co_id            INT NOT NULL,
    similarity_score FLOAT NOT NULL,

    UNIQUE (question_id, co_id),

    FOREIGN KEY (question_id)
        REFERENCES question(question_id)
        ON DELETE CASCADE,

    FOREIGN KEY (co_id)
        REFERENCES course_outcome(co_id)
        ON DELETE CASCADE
);

-- =====================================================
-- 13. QUIZ ATTEMPT TABLE
-- Records every quiz a student takes
-- co_id tracks which Course Outcome the quiz covered
-- =====================================================
CREATE TABLE quiz_attempt (
    attempt_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    subject_id      INT NOT NULL,
    co_id           INT NULL,
    score           INT DEFAULT 0,
    total_questions INT NOT NULL,
    attempted_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    FOREIGN KEY (subject_id)
        REFERENCES subject(subject_id)
        ON DELETE CASCADE,

    FOREIGN KEY (co_id)
        REFERENCES course_outcome(co_id)
        ON DELETE SET NULL
);

-- =====================================================
-- 14. FEEDBACK TABLE
-- Student feedback / suggestions
-- =====================================================
CREATE TABLE feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NULL,
    message     TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);

-- =====================================================
-- INDEXES FOR PERFORMANCE
-- =====================================================
CREATE INDEX idx_subject_course       ON subject(course_id);
CREATE INDEX idx_question_subject     ON question(subject_id);
CREATE INDEX idx_appearance_question  ON question_appearance(question_id);
CREATE INDEX idx_appearance_paper     ON question_appearance(paper_id);
CREATE INDEX idx_co_map_question      ON co_question_map(question_id);
CREATE INDEX idx_co_map_co            ON co_question_map(co_id);
CREATE INDEX idx_quiz_attempt_user    ON quiz_attempt(user_id);
CREATE INDEX idx_quiz_attempt_subject ON quiz_attempt(subject_id);
CREATE INDEX idx_topic_unit           ON topic(unit_id);
CREATE INDEX idx_syllabus_unit        ON syllabus_unit(syllabus_id);
CREATE INDEX idx_course_outcome       ON course_outcome(syllabus_id);

-- =====================================================
-- SAMPLE DATA TO TEST YOUR SETUP
-- =====================================================

-- Add a course
INSERT INTO course (course_name) VALUES ('BCA'), ('MCA'), ('B.Tech');

-- Add subjects
INSERT INTO subject (subject_name, subject_code, course_id)
VALUES
    ('Data Structures',         'BCA-DS-101',  1),
    ('Operating Systems',       'BCA-OS-102',  1),
    ('Database Management',     'BCA-DB-103',  1),
    ('Advanced Algorithms',     'MCA-AA-201',  2);

-- Add admin user (password is plain for testing — hash it in production)
INSERT INTO users (name, email, password, role, course_id)
VALUES ('Admin User', 'admin@smartquiz.com', 'admin123', 'admin', NULL);

-- Add student user
INSERT INTO users (name, email, password, role, course_id)
VALUES ('Test Student', 'student@smartquiz.com', 'student123', 'student', 1);

-- =====================================================
-- VERIFY ALL TABLES CREATED CORRECTLY
-- =====================================================
SHOW TABLES;
