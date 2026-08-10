USE careerpath_ai;

-- Sample user
INSERT INTO users (name, email, password, college, branch, year_of_study, career_goal, role)
VALUES ('Rinku Kumar', 'rinku@example.com', 'hashed_password', 'IIT Delhi', 'Computer Science', 3, 'Java Developer', 'USER');

-- Roadmaps
INSERT INTO roadmaps (title, description) VALUES
('Java Developer Roadmap', 'Step-by-step guide to become a successful Java Developer'),
('Frontend Developer Roadmap', 'Master HTML, CSS, JavaScript and React');

-- Roadmap steps
INSERT INTO roadmap_steps (roadmap_id, title, description, sequence_no) VALUES
(1, 'Java Fundamentals', 'Learn core Java syntax and OOP', 1),
(1, 'Object Oriented Programming', 'Deep dive into OOP principles', 2),
(1, 'Data Structures & Algorithms', 'Master DSA using Java', 3),
(1, 'Database (SQL)', 'Learn MySQL and query optimization', 4),
(1, 'Web Development', 'HTML, CSS, JavaScript basics', 5),
(1, 'Spring Framework', 'Introduction to Spring IoC and DI', 6),
(1, 'Spring Boot', 'Build REST APIs with Spring Boot', 7),
(1, 'System Design', 'Learn scalable system design', 8),
(1, 'Projects', 'Build 3-4 capstone projects', 9);

-- Skills
INSERT INTO skills (skill_name, category) VALUES
('Java', 'Programming'),
('Spring Boot', 'Framework'),
('MySQL', 'Database'),
('HTML & CSS', 'Frontend'),
('JavaScript', 'Frontend'),
('React', 'Frontend'),
('Data Structures', 'CS Fundamentals'),
('Algorithms', 'CS Fundamentals'),
('System Design', 'Architecture'),
('Docker', 'DevOps'),
('Git & GitHub', 'Tools'),
('REST APIs', 'Backend');

-- User skills
INSERT INTO user_skills (user_id, skill_id, status) VALUES
(1, 1, 'Learned'),
(1, 2, 'In Progress'),
(1, 3, 'Learned'),
(1, 4, 'Learned'),
(1, 5, 'In Progress'),
(1, 6, 'Not Started'),
(1, 7, 'In Progress'),
(1, 8, 'In Progress'),
(1, 9, 'Not Started'),
(1, 10, 'Not Started'),
(1, 11, 'Learned'),
(1, 12, 'Learned');

-- DSA Progress
INSERT INTO dsa_progress (user_id, easy_count, medium_count, hard_count, streak) VALUES
(1, 80, 120, 45, 17);

-- Resources
INSERT INTO resources (title, url, category, skill_name) VALUES
('Java Tutorial for Beginners', 'https://www.youtube.com/', 'Video', 'Java'),
('Spring Boot Full Course', 'https://www.youtube.com/', 'Video', 'Spring Boot'),
('OOPs Concepts in Java', 'https://www.baeldung.com/', 'Article', 'Java'),
('MySQL Crash Course', 'https://www.youtube.com/', 'Video', 'SQL'),
('REST API Best Practices', 'https://www.baeldung.com/', 'Article', 'Spring Boot'),
('System Design Basics', 'https://www.youtube.com/', 'Video', 'System Design');

-- Projects
INSERT INTO projects (title, description, difficulty, tech_stack) VALUES
('Job Portal', 'Build a full stack job portal', 'Intermediate', 'Spring Boot, React, MySQL'),
('Chat Application', 'Real time chat using WebSocket', 'Advanced', 'Spring Boot, WebSocket, React'),
('AI Blog Generator', 'Generate blogs using AI', 'Advanced', 'Spring Boot, OpenAI API, React');

-- Jobs
INSERT INTO jobs (company_name, role, location, description, salary, apply_link, deadline) VALUES
('Google', 'Software Engineer', 'Bangalore, India', 'Full stack development role', '18-25 LPA', 'https://careers.google.com/', '2024-06-30'),
('Amazon', 'SDE Intern', 'Hyderabad, India', 'Summer internship for SDE', '1.5 LPA stipend', 'https://www.amazon.jobs/', '2024-06-15'),
('Infosys', 'Java Developer', 'Pune, India', 'Java backend developer', '6-8 LPA', 'https://www.infosys.com/careers/', '2024-07-10'),
('Flipkart', 'Backend Developer Intern', 'Bangalore, India', 'Backend internship', '80k/month', 'https://www.flipkartcareers.com/', '2024-06-20');

-- Achievements
INSERT INTO achievements (user_id, title, description, badge_url) VALUES
(1, 'First Project', 'Completed your first project', ''),
(1, 'DSA Streak 7 Days', 'Solved DSA problems for 7 days straight', ''),
(1, 'Java Master', 'Marked Java as Learned', '');

-- Notifications
INSERT INTO notifications (user_id, title, message, is_read) VALUES
(1, 'Welcome to CareerPath.AI', 'Start your journey by exploring the roadmap!', false),
(1, 'New Resource Added', 'Check out the new Spring Boot Full Course', false);
