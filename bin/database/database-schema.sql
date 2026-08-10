CREATE DATABASE IF NOT EXISTS careerpath_ai;

USE careerpath_ai;

-- ===================================
-- MEMBER 1 TABLES
-- ===================================

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    password VARCHAR(255),
    college VARCHAR(100),
    branch VARCHAR(100),
    year_of_study INT,
    career_goal VARCHAR(100),
    role VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    title VARCHAR(200),
    message TEXT,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ===================================
-- MEMBER 2 TABLES
-- ===================================

CREATE TABLE roadmaps (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100),
    description TEXT
);

CREATE TABLE roadmap_steps (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    roadmap_id BIGINT,
    title VARCHAR(100),
    description TEXT,
    sequence_no INT
);

CREATE TABLE resources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200),
    url VARCHAR(500),
    category VARCHAR(100),
    skill_name VARCHAR(100)
);

CREATE TABLE projects (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200),
    description TEXT,
    difficulty VARCHAR(50),
    tech_stack VARCHAR(255)
);

-- ===================================
-- MEMBER 3 TABLES
-- ===================================

CREATE TABLE skills (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    skill_name VARCHAR(100),
    category VARCHAR(100)
);

CREATE TABLE user_skills (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    skill_id BIGINT,
    status VARCHAR(30)
);

CREATE TABLE dsa_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    easy_count INT,
    medium_count INT,
    hard_count INT,
    streak INT
);

CREATE TABLE achievements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    title VARCHAR(100),
    description TEXT,
    badge_url VARCHAR(255)
);

-- ===================================
-- MEMBER 4 TABLES
-- ===================================

CREATE TABLE resumes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    file_name VARCHAR(255),
    file_path VARCHAR(500),
    ats_score INT,
    feedback TEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(100),
    role VARCHAR(100),
    location VARCHAR(100),
    description TEXT,
    salary VARCHAR(100),
    apply_link VARCHAR(500),
    deadline DATE
);

CREATE TABLE applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    job_id BIGINT,
    status VARCHAR(30),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);