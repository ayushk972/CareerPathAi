-- ============================================================
-- CareerPath AI — Dynamic Roadmap Schema Additions
-- Append to existing career_pathai database
-- ============================================================

USE career_pathai;

-- 1. Career Tracks (14 paths)
CREATE TABLE IF NOT EXISTS career_tracks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(100),
    estimated_duration_months INT,
    demand_level VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Roadmap Stages (6 per track)
CREATE TABLE IF NOT EXISTS roadmap_stages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    career_track_id BIGINT NOT NULL,
    stage_name VARCHAR(100) NOT NULL,
    stage_order INT NOT NULL,
    description TEXT,
    FOREIGN KEY (career_track_id) REFERENCES career_tracks(id) ON DELETE CASCADE
);

-- 3. Roadmap Topics
CREATE TABLE IF NOT EXISTS roadmap_topics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stage_id BIGINT NOT NULL,
    topic_name VARCHAR(150) NOT NULL,
    description TEXT,
    estimated_hours INT DEFAULT 5,
    difficulty VARCHAR(20),
    display_order INT DEFAULT 1,
    FOREIGN KEY (stage_id) REFERENCES roadmap_stages(id) ON DELETE CASCADE
);

-- 4. Topic Dependencies (prerequisite graph)
CREATE TABLE IF NOT EXISTS topic_dependencies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    topic_id BIGINT NOT NULL,
    prerequisite_topic_id BIGINT NOT NULL,
    UNIQUE KEY uq_dep (topic_id, prerequisite_topic_id),
    FOREIGN KEY (topic_id) REFERENCES roadmap_topics(id) ON DELETE CASCADE,
    FOREIGN KEY (prerequisite_topic_id) REFERENCES roadmap_topics(id) ON DELETE CASCADE
);

-- 5. Learning Resources (linked to topics)
CREATE TABLE IF NOT EXISTS roadmap_learning_resources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    topic_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    type VARCHAR(20),
    url VARCHAR(500),
    duration VARCHAR(100),
    difficulty VARCHAR(20),
    is_free BOOLEAN DEFAULT TRUE,
    platform VARCHAR(100),
    FOREIGN KEY (topic_id) REFERENCES roadmap_topics(id) ON DELETE CASCADE
);

-- 6. Projects (per career track)
CREATE TABLE IF NOT EXISTS roadmap_projects (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    career_track_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    difficulty VARCHAR(20),
    github_reference VARCHAR(500),
    expected_duration VARCHAR(100),
    FOREIGN KEY (career_track_id) REFERENCES career_tracks(id) ON DELETE CASCADE
);

-- 7. Project Requirements (which topics unlock a project)
CREATE TABLE IF NOT EXISTS roadmap_project_requirements (
    project_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    PRIMARY KEY (project_id, topic_id),
    FOREIGN KEY (project_id) REFERENCES roadmap_projects(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES roadmap_topics(id) ON DELETE CASCADE
);

-- 8. User Roadmap Progress (enrollment tracking)
CREATE TABLE IF NOT EXISTS user_roadmap_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    career_track_id BIGINT NOT NULL,
    overall_progress_percent DOUBLE DEFAULT 0.0,
    start_date DATE,
    estimated_completion_date DATE,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    daily_study_hours INT DEFAULT 2,
    UNIQUE KEY uq_user_track (user_id, career_track_id),
    FOREIGN KEY (career_track_id) REFERENCES career_tracks(id)
);

-- 9. User Topic Progress (per-topic tracking)
CREATE TABLE IF NOT EXISTS user_topic_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    topic_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'LOCKED',
    assessment_passed BOOLEAN DEFAULT FALSE,
    assessment_score INT,
    completed_at TIMESTAMP NULL,
    UNIQUE KEY uq_user_topic (user_id, topic_id),
    FOREIGN KEY (topic_id) REFERENCES roadmap_topics(id)
);

-- 10. Assessments (one per topic)
CREATE TABLE IF NOT EXISTS assessments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    topic_id BIGINT UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    type VARCHAR(20),
    passing_score INT DEFAULT 70,
    total_questions INT DEFAULT 10,
    questions_bank_json TEXT,
    FOREIGN KEY (topic_id) REFERENCES roadmap_topics(id)
);

-- 11. Career Readiness Scores
CREATE TABLE IF NOT EXISTS career_readiness_scores (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,
    skill_score DOUBLE DEFAULT 0.0,
    project_score DOUBLE DEFAULT 0.0,
    dsa_score DOUBLE DEFAULT 0.0,
    resume_score DOUBLE DEFAULT 0.0,
    mock_interview_score DOUBLE DEFAULT 0.0,
    total_score DOUBLE DEFAULT 0.0,
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 12. Weekly Plans
CREATE TABLE IF NOT EXISTS weekly_plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    career_track_id BIGINT,
    week_number INT,
    topics_json TEXT,
    hours_per_day INT,
    week_start_date DATE,
    week_end_date DATE,
    total_hours INT,
    FOREIGN KEY (career_track_id) REFERENCES career_tracks(id)
);
