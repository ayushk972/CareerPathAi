-- ============================================================
-- CareerPath AI — Complete Seed Data for 14 Career Tracks
-- ============================================================
USE career_pathai;

-- ============================================================
-- CAREER TRACKS
-- ============================================================
INSERT INTO career_tracks (name, description, icon, estimated_duration_months, demand_level) VALUES
('Java Full Stack', 'Master Java backend with Spring Boot and React/Angular frontend. Build enterprise-grade applications.', 'java', 12, 'HIGH'),
('Python Full Stack', 'Full stack development with Python Django/FastAPI and React. Versatile and in-demand stack.', 'python', 10, 'HIGH'),
('Frontend Developer', 'Master modern frontend: HTML, CSS, JavaScript, React, TypeScript. Build stunning UIs.', 'react', 8, 'HIGH'),
('Backend Developer', 'Deep dive into APIs, databases, system design, and server-side programming.', 'server', 10, 'HIGH'),
('DevOps Engineer', 'CI/CD, containerization, cloud automation, and infrastructure as code.', 'devops', 12, 'HIGH'),
('Data Scientist', 'Statistics, machine learning, data visualization and analysis at scale.', 'data', 14, 'HIGH'),
('AI/ML Engineer', 'Deep learning, neural networks, model deployment and AI system design.', 'ai', 16, 'HIGH'),
('Python with AI/ML', 'Python fundamentals combined with practical AI/ML applications.', 'python-ai', 12, 'HIGH'),
('Android Developer', 'Native Android apps with Kotlin, Jetpack Compose, and Android SDK.', 'android', 10, 'MEDIUM'),
('Flutter Developer', 'Cross-platform mobile apps with Flutter and Dart for iOS and Android.', 'flutter', 9, 'MEDIUM'),
('Cybersecurity Engineer', 'Ethical hacking, network security, penetration testing, and SOC operations.', 'security', 14, 'HIGH'),
('Blockchain Developer', 'Smart contracts, DeFi, Web3, Solidity, and decentralized applications.', 'blockchain', 12, 'MEDIUM'),
('Cloud Engineer', 'AWS/GCP/Azure architecture, serverless, Kubernetes, and cloud-native design.', 'cloud', 14, 'HIGH'),
('Game Developer', 'Game design, Unity/Unreal Engine, C#, physics, and multiplayer systems.', 'game', 12, 'MEDIUM');

-- ============================================================
-- TRACK 1: JAVA FULL STACK
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(1, 'Foundation', 1, 'Core Java programming fundamentals'),
(1, 'Core Skills', 2, 'OOP, Data Structures, Databases'),
(1, 'Backend Development', 3, 'Spring Framework, REST APIs, Security'),
(1, 'Frontend Development', 4, 'HTML, CSS, JavaScript, React'),
(1, 'Projects & DevOps', 5, 'Full stack projects, Git, Docker, Deployment'),
(1, 'Interview Preparation', 6, 'DSA, System Design, Mock Interviews');

-- Stage 1: Foundation
INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=1), 'Java Basics', 'Variables, data types, operators, conditionals, loops', 15, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=1), 'Java Arrays & Strings', 'Arrays, String manipulation, StringBuilder', 10, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=1), 'OOP Concepts', 'Classes, objects, inheritance, polymorphism, encapsulation, abstraction', 20, 'BEGINNER', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=1), 'Java Collections', 'List, Set, Map, Queue, Iterator', 15, 'INTERMEDIATE', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=1), 'Exception Handling', 'try-catch-finally, custom exceptions, throws', 8, 'BEGINNER', 5),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=1), 'Java Generics', 'Generic classes, methods, bounded wildcards', 8, 'INTERMEDIATE', 6);

-- Stage 2: Core Skills
INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=2), 'Data Structures & Algorithms', 'Arrays, LinkedList, Stack, Queue, Trees, Graphs, Sorting, Searching', 40, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=2), 'JDBC & Database Connectivity', 'JDBC API, connection pooling, prepared statements', 12, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=2), 'MySQL & SQL Queries', 'DDL, DML, joins, subqueries, indexing, transactions', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=2), 'Maven & Build Tools', 'Maven lifecycle, pom.xml, dependencies, plugins', 8, 'BEGINNER', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=2), 'Git & Version Control', 'Git commands, branching, merging, GitHub workflows', 10, 'BEGINNER', 5);

-- Stage 3: Backend Development
INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=3), 'Spring Core & IoC', 'Dependency Injection, ApplicationContext, Bean lifecycle', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=3), 'Spring Boot', 'Auto-configuration, starters, application.properties, embedded server', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=3), 'Spring Data JPA & Hibernate', 'Entities, repositories, JPQL, relationships, transactions', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=3), 'REST API Development', 'RESTful design, @RestController, HTTP methods, status codes', 15, 'INTERMEDIATE', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=3), 'Spring Security & JWT', 'Authentication, authorization, JWT tokens, filters, roles', 20, 'ADVANCED', 5),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=3), 'Microservices Architecture', 'Service discovery, API Gateway, Feign client, circuit breaker', 25, 'ADVANCED', 6);

-- Stage 4: Frontend Development
INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=4), 'HTML & CSS Fundamentals', 'Semantic HTML, CSS box model, flexbox, grid, responsive design', 15, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=4), 'JavaScript ES6+', 'Arrow functions, promises, async/await, destructuring, modules', 25, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=4), 'React Fundamentals', 'Components, props, state, hooks, routing, context', 30, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=4), 'API Integration with Axios', 'Axios, fetch, CORS, JWT auth header, error handling', 10, 'INTERMEDIATE', 4);

-- Stage 5: Projects & DevOps
INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=5), 'Docker & Containerization', 'Dockerfile, docker-compose, images, volumes, networking', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=5), 'CI/CD Pipelines', 'GitHub Actions, Jenkins basics, automated testing, deployment', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=5), 'AWS Deployment Basics', 'EC2, S3, RDS, elastic beanstalk, load balancing', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=5), 'Full Stack Capstone Project', 'Build and deploy a complete Java Spring Boot + React application', 50, 'ADVANCED', 4);

-- Stage 6: Interview Preparation
INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=6), 'Core Java Interview Questions', 'OOP, collections, multithreading, memory management', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=6), 'Spring Boot Interview Questions', 'Architecture, annotations, security, JPA best practices', 15, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=6), 'System Design Fundamentals', 'Scalability, load balancing, caching, databases, microservices', 30, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=1 AND stage_order=6), 'Behavioral Interview Prep', 'STAR method, common HR questions, communication skills', 10, 'BEGINNER', 4);

-- Topic Dependencies for Java Full Stack (by name lookup)
-- OOP depends on Java Basics
INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'OOP Concepts' AND p.topic_name = 'Java Basics' AND t.id != p.id
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Java Collections' AND p.topic_name = 'OOP Concepts'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Data Structures & Algorithms' AND p.topic_name = 'Java Collections'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Spring Core & IoC' AND p.topic_name = 'Data Structures & Algorithms'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Spring Boot' AND p.topic_name = 'Spring Core & IoC'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Spring Data JPA & Hibernate' AND p.topic_name = 'Spring Boot'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'REST API Development' AND p.topic_name = 'Spring Boot'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Spring Security & JWT' AND p.topic_name = 'REST API Development'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO topic_dependencies (topic_id, prerequisite_topic_id)
SELECT t.id, p.id FROM roadmap_topics t, roadmap_topics p
WHERE t.topic_name = 'Microservices Architecture' AND p.topic_name = 'Spring Security & JWT'
AND t.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1)
AND p.stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

-- Projects for Java Full Stack
INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(1, 'Student Management System', 'CRUD application for managing students with MySQL database', 'BEGINNER', 'github.com/careerpath/student-mgmt', '2 weeks'),
(1, 'Library Management System', 'Full CRUD with Spring Boot, JPA, validation and REST APIs', 'INTERMEDIATE', 'github.com/careerpath/library-mgmt', '3 weeks'),
(1, 'E-Commerce Backend', 'Product catalog, cart, orders, payments API with Spring Boot + Security', 'ADVANCED', 'github.com/careerpath/ecommerce-backend', '6 weeks'),
(1, 'Job Portal Full Stack', 'Complete job portal with React frontend, Spring Boot backend, JWT auth', 'ADVANCED', 'github.com/careerpath/job-portal', '8 weeks'),
(1, 'Microservices Chat App', 'Real-time chat using WebSocket, multiple microservices, Docker', 'ADVANCED', 'github.com/careerpath/chat-micro', '10 weeks');

-- Learning Resources for Java Basics
INSERT INTO roadmap_learning_resources (topic_id, title, type, url, duration, difficulty, is_free, platform)
SELECT id, 'Java Tutorial for Beginners - Telusko', 'VIDEO', 'https://www.youtube.com/watch?v=eIrMbAQSU34', '13 hours', 'BEGINNER', true, 'YouTube'
FROM roadmap_topics WHERE topic_name = 'Java Basics' AND stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO roadmap_learning_resources (topic_id, title, type, url, duration, difficulty, is_free, platform)
SELECT id, 'Java Programming - GeeksforGeeks', 'ARTICLE', 'https://www.geeksforgeeks.org/java/', '10 hours', 'BEGINNER', true, 'GeeksforGeeks'
FROM roadmap_topics WHERE topic_name = 'Java Basics' AND stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

INSERT INTO roadmap_learning_resources (topic_id, title, type, url, duration, difficulty, is_free, platform)
SELECT id, 'Head First Java Book', 'COURSE', 'https://www.oreilly.com/library/view/head-first-java/', '30 hours', 'BEGINNER', false, 'O Reilly'
FROM roadmap_topics WHERE topic_name = 'Java Basics' AND stage_id IN (SELECT id FROM roadmap_stages WHERE career_track_id=1);

-- ============================================================
-- TRACK 2: PYTHON FULL STACK
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(2, 'Python Foundation', 1, 'Python basics, data types, functions'),
(2, 'Core Skills', 2, 'OOP, File I/O, Modules, Virtual Environments'),
(2, 'Backend with Django/FastAPI', 3, 'Web frameworks, REST APIs, ORM, Authentication'),
(2, 'Frontend with React', 4, 'JavaScript, React, API integration'),
(2, 'Database & Deployment', 5, 'PostgreSQL, Docker, AWS, CI/CD'),
(2, 'Interview Preparation', 6, 'Python internals, Django interview, System Design');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=1), 'Python Basics', 'Syntax, variables, data types, control flow', 12, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=1), 'Python Functions & Modules', 'Functions, lambda, *args/**kwargs, modules, packages', 10, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=1), 'Python Data Structures', 'Lists, tuples, sets, dictionaries, comprehensions', 12, 'BEGINNER', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=2), 'Python OOP', 'Classes, inheritance, magic methods, decorators', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=2), 'File I/O & Error Handling', 'File operations, exceptions, context managers', 8, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=2), 'Python for Data & APIs', 'requests, json, pandas basics, environment management', 10, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=3), 'Django Fundamentals', 'Models, views, templates, URL routing, admin panel', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=3), 'Django REST Framework', 'Serializers, ViewSets, permissions, JWT auth', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=3), 'FastAPI Introduction', 'Pydantic, dependency injection, async, OpenAPI docs', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=3), 'PostgreSQL with SQLAlchemy', 'Database modeling, ORM, migrations with Alembic', 15, 'INTERMEDIATE', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=4), 'JavaScript & React', 'JavaScript ES6, React hooks, state management', 30, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=4), 'Axios & API Integration', 'REST calls, authentication headers, error handling', 10, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=5), 'Docker for Python', 'Dockerizing Python apps, docker-compose, volumes', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=5), 'Deployment on AWS/Heroku', 'EC2, Elastic Beanstalk, Heroku, environment vars', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=6), 'Python Interview Questions', 'GIL, generators, decorators, metaclasses', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=6), 'Django Deep Dive Interview', 'ORM queries, signals, caching, performance', 15, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=2 AND stage_order=6), 'System Design for Python Devs', 'Scalable APIs, caching, message queues', 25, 'ADVANCED', 3);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(2, 'Blog Application', 'Django blog with user auth, CRUD posts, comments', 'BEGINNER', 'github.com/careerpath/django-blog', '2 weeks'),
(2, 'Task Management API', 'FastAPI REST API with JWT, PostgreSQL, Docker', 'INTERMEDIATE', 'github.com/careerpath/task-api', '3 weeks'),
(2, 'E-Commerce Platform', 'Full stack Django + React e-commerce with payment integration', 'ADVANCED', 'github.com/careerpath/py-ecommerce', '8 weeks');

-- ============================================================
-- TRACK 3: FRONTEND DEVELOPER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(3, 'Web Foundations', 1, 'HTML, CSS, responsive design basics'),
(3, 'JavaScript Core', 2, 'JavaScript ES6+, DOM manipulation, async programming'),
(3, 'React Ecosystem', 3, 'React, state management, routing, testing'),
(3, 'Advanced Frontend', 4, 'TypeScript, Next.js, performance optimization'),
(3, 'Tools & Deployment', 5, 'Webpack, Vite, CI/CD, Netlify/Vercel'),
(3, 'Interview Preparation', 6, 'Frontend system design, coding challenges, portfolio');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=1), 'HTML5 Fundamentals', 'Semantic HTML, forms, accessibility, SEO basics', 10, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=1), 'CSS3 & Styling', 'Selectors, box model, flexbox, grid, animations', 20, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=1), 'Responsive Design', 'Media queries, mobile-first, Bootstrap basics', 12, 'BEGINNER', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=2), 'JavaScript Fundamentals', 'Variables, functions, arrays, objects, DOM', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=2), 'JavaScript ES6+', 'Arrow functions, promises, async/await, destructuring, modules', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=2), 'DOM & BOM APIs', 'Event handling, fetch API, localStorage, Web APIs', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=3), 'React Fundamentals', 'JSX, components, props, state, lifecycle', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=3), 'React Hooks & Context', 'useState, useEffect, useContext, custom hooks', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=3), 'React Router & Redux', 'Client-side routing, global state management', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=4), 'TypeScript', 'Types, interfaces, generics, React + TypeScript', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=4), 'Next.js', 'SSR, SSG, App Router, API routes, SEO optimization', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=4), 'Testing React Apps', 'Jest, React Testing Library, end-to-end tests', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=5), 'Build Tools & Bundlers', 'Webpack, Vite, Babel, code splitting, tree shaking', 12, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=5), 'Frontend Deployment', 'Vercel, Netlify, GitHub Pages, environment variables', 8, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=6), 'Frontend Interview Questions', 'JavaScript internals, React concepts, CSS tricks', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=6), 'Frontend System Design', 'Component architecture, performance, accessibility', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=3 AND stage_order=6), 'Portfolio & GitHub', 'Building a professional portfolio and GitHub profile', 15, 'BEGINNER', 3);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(3, 'Portfolio Website', 'Personal portfolio with responsive design and animations', 'BEGINNER', 'github.com/careerpath/portfolio', '1 week'),
(3, 'Weather App', 'React app consuming weather API with beautiful UI', 'INTERMEDIATE', 'github.com/careerpath/weather-app', '2 weeks'),
(3, 'E-Commerce UI', 'Full-featured React e-commerce frontend with Redux', 'ADVANCED', 'github.com/careerpath/shop-ui', '6 weeks'),
(3, 'Next.js Blog Platform', 'Full-featured blog with SSR, auth, and CMS integration', 'ADVANCED', 'github.com/careerpath/next-blog', '5 weeks');

-- ============================================================
-- TRACK 4: BACKEND DEVELOPER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(4, 'Programming Foundation', 1, 'Choose a backend language: Java, Python, or Node.js'),
(4, 'Databases & Storage', 2, 'Relational and NoSQL databases'),
(4, 'API Design & Development', 3, 'RESTful APIs, GraphQL, gRPC'),
(4, 'Security & Authentication', 4, 'JWT, OAuth, RBAC, HTTPS'),
(4, 'Architecture & Scalability', 5, 'Caching, queues, microservices, system design'),
(4, 'Interview Preparation', 6, 'Backend interview questions, system design problems');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=1), 'Choose Backend Language', 'Java / Python / Node.js - fundamentals and ecosystem', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=1), 'Data Structures for Backend', 'Arrays, hash maps, trees, graphs for backend use cases', 30, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=1), 'Linux & Command Line', 'Shell commands, file system, scripting basics', 10, 'BEGINNER', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=2), 'SQL & Relational Databases', 'MySQL/PostgreSQL, joins, indexes, transactions, normalization', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=2), 'NoSQL Databases', 'MongoDB, Redis, Cassandra — when and how to use', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=2), 'Database Design & ORM', 'ER modeling, migrations, JPA/SQLAlchemy/Mongoose', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=3), 'RESTful API Design', 'HTTP methods, status codes, versioning, HATEOAS', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=3), 'API Documentation', 'Swagger/OpenAPI, Postman collections', 8, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=3), 'GraphQL Basics', 'Schema, resolvers, queries, mutations, subscriptions', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=4), 'JWT & Session Auth', 'Token-based auth, refresh tokens, session management', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=4), 'OAuth 2.0 & SSO', 'OAuth flow, Google/GitHub login, PKCE', 15, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=4), 'API Security Best Practices', 'Rate limiting, input validation, SQL injection prevention', 12, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=5), 'Caching with Redis', 'Cache strategies, Redis pub/sub, session storage', 15, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=5), 'Message Queues', 'RabbitMQ, Kafka basics, async processing patterns', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=5), 'Microservices Design', 'Service decomposition, communication patterns, DDD', 25, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=6), 'Backend System Design', 'URL shortener, Twitter feed, ride sharing — design problems', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=4 AND stage_order=6), 'Backend Interview Questions', 'Language-specific, DB, API, concurrency questions', 20, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(4, 'RESTful Blog API', 'CRUD API with auth, validation, and documentation', 'BEGINNER', 'github.com/careerpath/blog-api', '2 weeks'),
(4, 'Social Media Backend', 'Posts, follows, likes, feed algorithm', 'ADVANCED', 'github.com/careerpath/social-backend', '6 weeks'),
(4, 'Real-Time Notification System', 'WebSocket + Redis pub/sub notification service', 'ADVANCED', 'github.com/careerpath/realtime-notify', '4 weeks');

-- ============================================================
-- TRACK 5: DEVOPS ENGINEER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(5, 'Linux & Networking', 1, 'Linux fundamentals, networking, shell scripting'),
(5, 'Version Control & CI/CD', 2, 'Git, GitHub Actions, Jenkins, GitLab CI'),
(5, 'Containerization', 3, 'Docker, container networking, orchestration basics'),
(5, 'Kubernetes & Orchestration', 4, 'K8s architecture, deployments, services, Helm'),
(5, 'Cloud Platforms', 5, 'AWS/GCP/Azure services, IaC with Terraform'),
(5, 'Monitoring & Security', 6, 'Prometheus, Grafana, ELK stack, DevSecOps');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=1), 'Linux Fundamentals', 'File system, permissions, processes, networking commands', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=1), 'Shell Scripting (Bash)', 'Variables, loops, functions, cron jobs, automation', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=1), 'Networking Basics', 'TCP/IP, DNS, HTTP/S, load balancing, firewalls', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=2), 'Git & GitHub Advanced', 'Branching strategies, PR workflows, hooks, GitOps', 12, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=2), 'GitHub Actions & Jenkins', 'CI/CD pipelines, build, test, deploy automation', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=2), 'Artifact Management', 'Docker registries, Maven repos, npm packages', 10, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=3), 'Docker Deep Dive', 'Dockerfile best practices, multi-stage builds, volumes, networking', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=3), 'Docker Compose', 'Multi-container apps, service networking, override files', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=4), 'Kubernetes Architecture', 'Pods, nodes, control plane, etcd, kube-proxy', 25, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=4), 'Kubernetes Deployments', 'ReplicaSets, services, ingress, configmaps, secrets', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=4), 'Helm Charts', 'Package management for K8s, templating, releases', 15, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=5), 'AWS Core Services', 'EC2, S3, RDS, VPC, IAM, CloudFormation', 30, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=5), 'Terraform & IaC', 'Infrastructure as code, state management, modules', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=5), 'Ansible Configuration Mgmt', 'Playbooks, roles, inventory, idempotency', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=6), 'Monitoring with Prometheus & Grafana', 'Metrics, dashboards, alerting, PromQL', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=6), 'ELK Stack Logging', 'Elasticsearch, Logstash, Kibana — log aggregation', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=5 AND stage_order=6), 'DevSecOps Basics', 'SAST, DAST, container scanning, secrets management', 15, 'ADVANCED', 3);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(5, 'Dockerized Web App', 'Containerize a full-stack app with docker-compose', 'INTERMEDIATE', 'github.com/careerpath/docker-webapp', '2 weeks'),
(5, 'CI/CD Pipeline', 'Full GitHub Actions pipeline: build, test, deploy to AWS', 'INTERMEDIATE', 'github.com/careerpath/cicd-pipeline', '3 weeks'),
(5, 'K8s Cluster Deployment', 'Deploy microservices on Kubernetes with Helm and monitoring', 'ADVANCED', 'github.com/careerpath/k8s-deploy', '8 weeks');

-- ============================================================
-- TRACK 6: DATA SCIENTIST
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(6, 'Python & Statistics', 1, 'Python for data science, statistics, probability'),
(6, 'Data Analysis', 2, 'Pandas, NumPy, Matplotlib, Seaborn, EDA'),
(6, 'Machine Learning', 3, 'Scikit-learn, regression, classification, clustering'),
(6, 'Advanced ML', 4, 'Ensemble methods, feature engineering, model evaluation'),
(6, 'Big Data & SQL', 5, 'SQL, Spark, data pipelines, warehouses'),
(6, 'Interview Preparation', 6, 'Statistics interview, ML concepts, case studies');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=1), 'Python for Data Science', 'NumPy, Pandas basics, Jupyter notebooks', 15, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=1), 'Statistics & Probability', 'Descriptive stats, distributions, hypothesis testing, p-values', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=1), 'Linear Algebra for DS', 'Vectors, matrices, eigenvalues — applied to ML', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=2), 'Pandas & Data Wrangling', 'DataFrames, merging, groupby, cleaning, reshaping', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=2), 'Data Visualization', 'Matplotlib, Seaborn, Plotly, storytelling with data', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=2), 'Exploratory Data Analysis', 'EDA workflows, outlier detection, correlation analysis', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=3), 'Supervised Learning', 'Linear/logistic regression, decision trees, SVM, KNN', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=3), 'Unsupervised Learning', 'K-means, DBSCAN, PCA, dimensionality reduction', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=3), 'Model Evaluation & Metrics', 'Cross-validation, confusion matrix, ROC-AUC, RMSE', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=4), 'Ensemble Methods', 'Random Forest, Gradient Boosting, XGBoost, LightGBM', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=4), 'Feature Engineering', 'Feature selection, encoding, scaling, creation', 15, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=4), 'Time Series Analysis', 'ARIMA, SARIMA, Prophet, forecasting', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=5), 'SQL for Data Science', 'Complex queries, window functions, CTEs', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=5), 'Apache Spark Basics', 'RDDs, DataFrames, Spark SQL, PySpark', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=6), 'Statistics Interview Questions', 'Probability puzzles, A/B testing, Bayesian inference', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=6), 'ML Concepts Interview', 'Bias-variance, overfitting, feature selection, algorithms', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=6 AND stage_order=6), 'Data Science Case Studies', 'Business problems, data-driven decisions, presentation', 20, 'ADVANCED', 3);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(6, 'EDA on Real Dataset', 'Exploratory analysis of a Kaggle dataset with visualization', 'BEGINNER', 'github.com/careerpath/eda-project', '2 weeks'),
(6, 'House Price Prediction', 'Regression model for predicting prices using real data', 'INTERMEDIATE', 'github.com/careerpath/house-price-ml', '3 weeks'),
(6, 'Customer Churn Analysis', 'Classification model with business insights and dashboard', 'ADVANCED', 'github.com/careerpath/churn-analysis', '5 weeks'),
(6, 'End-to-End ML Pipeline', 'Feature engineering, model training, API serving, monitoring', 'ADVANCED', 'github.com/careerpath/ml-pipeline', '8 weeks');

-- ============================================================
-- TRACK 7: AI/ML ENGINEER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(7, 'Math & Python Foundation', 1, 'Linear algebra, calculus, probability, Python ML stack'),
(7, 'Classical ML', 2, 'Scikit-learn, feature engineering, model deployment'),
(7, 'Deep Learning', 3, 'Neural networks, CNNs, RNNs with TensorFlow/PyTorch'),
(7, 'NLP & Computer Vision', 4, 'Text processing, transformers, image recognition'),
(7, 'MLOps & Deployment', 5, 'Model serving, MLflow, Docker, cloud deployment'),
(7, 'Interview Preparation', 6, 'ML system design, research paper reading, coding');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=1), 'Math for ML', 'Linear algebra, calculus, probability and statistics refresher', 30, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=1), 'Python ML Stack', 'NumPy, Pandas, Matplotlib, Scikit-learn overview', 15, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=2), 'Machine Learning Fundamentals', 'Regression, classification, evaluation, pipelines', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=2), 'Feature Engineering & Selection', 'Encoding, scaling, feature importance, selection', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=3), 'Neural Networks from Scratch', 'Perceptrons, backpropagation, activation functions, layers', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=3), 'TensorFlow / PyTorch', 'Framework basics, tensors, autograd, training loops', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=3), 'CNNs & Image Processing', 'Convolutional layers, pooling, ResNet, transfer learning', 25, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=3), 'RNNs & Sequence Models', 'LSTM, GRU, seq2seq, attention mechanism', 25, 'ADVANCED', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=4), 'NLP & Text Processing', 'Tokenization, embeddings, BERT, transformers (HuggingFace)', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=4), 'Computer Vision Advanced', 'YOLO, object detection, segmentation, GANs', 30, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=4), 'Large Language Models', 'GPT architecture, prompt engineering, fine-tuning', 25, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=5), 'MLOps Fundamentals', 'MLflow, experiment tracking, model registry, versioning', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=5), 'Model Serving & APIs', 'FastAPI, TorchServe, TF Serving, REST/gRPC', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=5), 'Cloud ML Platforms', 'AWS SageMaker, GCP Vertex AI, Azure ML', 25, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=6), 'ML System Design', 'Recommendation systems, search, fraud detection design', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=7 AND stage_order=6), 'ML Interview Questions', 'Concepts, math derivations, coding challenges', 25, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(7, 'Image Classifier', 'CNN-based image classifier with transfer learning', 'INTERMEDIATE', 'github.com/careerpath/image-classifier', '3 weeks'),
(7, 'Sentiment Analysis App', 'BERT-based sentiment analysis with REST API serving', 'ADVANCED', 'github.com/careerpath/sentiment-api', '4 weeks'),
(7, 'Recommendation Engine', 'Collaborative filtering recommendation system', 'ADVANCED', 'github.com/careerpath/recommender', '6 weeks'),
(7, 'LLM-Powered Chatbot', 'RAG-based chatbot with document QA using LangChain', 'ADVANCED', 'github.com/careerpath/llm-chatbot', '8 weeks');

-- ============================================================
-- TRACK 8: PYTHON WITH AI/ML
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(8, 'Python Essentials', 1, 'Python programming fundamentals'),
(8, 'Data Manipulation', 2, 'NumPy, Pandas, Matplotlib'),
(8, 'Classical Machine Learning', 3, 'Scikit-learn, ML algorithms'),
(8, 'Deep Learning Introduction', 4, 'TensorFlow/PyTorch, neural networks'),
(8, 'Practical AI Projects', 5, 'Real-world AI applications'),
(8, 'AI Interview Preparation', 6, 'Python + AI interview questions');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=1), 'Python Programming', 'Variables, control flow, functions, OOP in Python', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=1), 'Python Libraries Ecosystem', 'pip, virtual environments, popular libraries overview', 8, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=2), 'NumPy Arrays', 'Array operations, broadcasting, mathematical functions', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=2), 'Pandas Data Analysis', 'Series, DataFrames, cleaning, groupby, visualization', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=2), 'Matplotlib & Seaborn', 'Plots, charts, visualization best practices', 12, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=3), 'Scikit-learn ML', 'Regression, classification, model selection', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=3), 'Model Optimization', 'Hyperparameter tuning, cross-validation, pipelines', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=4), 'Neural Networks Basics', 'Perceptrons, layers, activation, loss functions', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=4), 'TensorFlow/Keras', 'Sequential API, CNN, RNN, training and evaluation', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=4), 'Transfer Learning & Fine-tuning', 'Pre-trained models, feature extraction, fine-tuning', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=5), 'NLP with Python', 'NLTK, SpaCy, transformers, text classification', 25, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=5), 'Computer Vision Project', 'OpenCV, object detection, face recognition', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=5), 'AI API Integration', 'OpenAI, Groq, HuggingFace APIs in Python apps', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=6), 'Python AI Interview', 'Python internals, ML concepts, coding problems', 25, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=8 AND stage_order=6), 'AI Ethics & Bias', 'Fairness, explainability, responsible AI', 10, 'INTERMEDIATE', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(8, 'Python Data Analysis Dashboard', 'Pandas + Streamlit dashboard for data insights', 'INTERMEDIATE', 'github.com/careerpath/py-dashboard', '2 weeks'),
(8, 'ML Model Web App', 'Trained ML model served as FastAPI app with frontend', 'ADVANCED', 'github.com/careerpath/ml-webapp', '5 weeks'),
(8, 'AI Chatbot', 'Python chatbot using OpenAI/Groq API with memory', 'ADVANCED', 'github.com/careerpath/py-chatbot', '4 weeks');

-- ============================================================
-- TRACK 9: ANDROID DEVELOPER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(9, 'Kotlin Fundamentals', 1, 'Kotlin language basics and Android SDK introduction'),
(9, 'Android Core', 2, 'Activities, Fragments, Layouts, Navigation'),
(9, 'Advanced Android', 3, 'Jetpack Compose, ViewModel, LiveData, Room'),
(9, 'Networking & APIs', 4, 'Retrofit, Coroutines, REST API integration'),
(9, 'Publishing & Projects', 5, 'Play Store deployment, performance, projects'),
(9, 'Interview Preparation', 6, 'Android interview questions, design patterns');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=1), 'Kotlin Basics', 'Variables, functions, null safety, collections, lambdas', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=1), 'Android Studio Setup', 'IDE setup, AVD, project structure, Gradle', 8, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=2), 'Activities & Intents', 'Activity lifecycle, intents, back stack, permissions', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=2), 'UI Design with XML', 'Layouts, Views, RecyclerView, Adapters', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=2), 'Fragments & Navigation', 'Fragment lifecycle, NavComponent, bottom navigation', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=3), 'Jetpack Compose', 'Composables, state, recomposition, animations', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=3), 'ViewModel & LiveData', 'MVVM pattern, data binding, state hoisting', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=3), 'Room Database', 'Entities, DAOs, RoomDatabase, migrations', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=4), 'Kotlin Coroutines', 'Async programming, suspend functions, flows', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=4), 'Retrofit & API Integration', 'REST calls, Gson, interceptors, error handling', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=4), 'Firebase Integration', 'Authentication, Firestore, push notifications, crash reporting', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=5), 'Play Store Publishing', 'APK signing, release build, Play Console, ASO', 10, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=5), 'Android Performance', 'Memory management, profiling, battery optimization', 15, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=6), 'Android Interview Questions', 'Lifecycle, architecture patterns, threading, coroutines', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=9 AND stage_order=6), 'Android Architecture Patterns', 'MVP, MVVM, MVI, clean architecture', 20, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(9, 'To-Do App', 'Task manager with Room DB, ViewModel, and notifications', 'BEGINNER', 'github.com/careerpath/todo-android', '2 weeks'),
(9, 'Weather App', 'OpenWeatherMap API with Jetpack Compose UI', 'INTERMEDIATE', 'github.com/careerpath/weather-android', '3 weeks'),
(9, 'Social News App', 'News feed with Firebase, bookmarks, and dark mode', 'ADVANCED', 'github.com/careerpath/news-android', '6 weeks');

-- ============================================================
-- TRACK 10: FLUTTER DEVELOPER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(10, 'Dart Fundamentals', 1, 'Dart language basics for Flutter development'),
(10, 'Flutter UI', 2, 'Widgets, layouts, navigation, state management'),
(10, 'State Management', 3, 'Provider, Riverpod, BLoC pattern'),
(10, 'Backend Integration', 4, 'APIs, Firebase, local storage'),
(10, 'Deployment & Projects', 5, 'Android/iOS publishing, CI/CD'),
(10, 'Interview Preparation', 6, 'Flutter/Dart interview questions');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=1), 'Dart Basics', 'Variables, functions, OOP, async programming in Dart', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=1), 'Flutter Setup & First App', 'SDK setup, hot reload, widget tree, pubspec.yaml', 8, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=2), 'Flutter Core Widgets', 'Container, Column, Row, ListView, Stack, Scaffold', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=2), 'Flutter Navigation', 'Named routes, Navigator 2.0, GoRouter', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=2), 'Flutter Animations', 'Implicit animations, AnimationController, Hero', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=3), 'setState & InheritedWidget', 'Basic state management, lifting state', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=3), 'Provider & Riverpod', 'Reactive state management, providers, notifiers', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=3), 'BLoC Pattern', 'Business Logic Component, events, states, streams', 25, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=4), 'REST API with Dio', 'HTTP requests, JSON parsing, error handling, interceptors', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=4), 'Firebase with Flutter', 'Authentication, Firestore, storage, notifications', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=4), 'Local Storage', 'SharedPreferences, SQLite (sqflite), Hive', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=5), 'Flutter Testing', 'Unit, widget, integration tests, mocking', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=5), 'App Store Publishing', 'Android APK, iOS build, release configuration', 10, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=6), 'Flutter Interview Questions', 'Widget lifecycle, state management, Dart concepts', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=10 AND stage_order=6), 'Performance Optimization', 'Widget rebuilds, lazy loading, profiling', 15, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(10, 'Flutter Todo App', 'Task manager with Riverpod and local storage', 'BEGINNER', 'github.com/careerpath/flutter-todo', '2 weeks'),
(10, 'Flutter E-Commerce App', 'Shopping app with BLoC, Firebase, and payment', 'ADVANCED', 'github.com/careerpath/flutter-shop', '8 weeks'),
(10, 'Social Chat App', 'Real-time chat with Firebase, Flutter, and push notifications', 'ADVANCED', 'github.com/careerpath/flutter-chat', '6 weeks');

-- ============================================================
-- TRACK 11: CYBERSECURITY ENGINEER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(11, 'Networking & OS Fundamentals', 1, 'TCP/IP, networking protocols, Linux, Windows security'),
(11, 'Security Concepts', 2, 'Cryptography, CIA triad, threat modeling, OWASP'),
(11, 'Ethical Hacking', 3, 'Penetration testing, tools, methodologies'),
(11, 'Defensive Security', 4, 'SOC, SIEM, incident response, forensics'),
(11, 'Certifications & Specialization', 5, 'CEH, CompTIA Security+, OSCP prep'),
(11, 'Interview Preparation', 6, 'Security interview questions, CTF challenges');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=1), 'Networking Fundamentals', 'OSI model, TCP/IP, subnetting, DNS, HTTP, TLS', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=1), 'Linux for Security', 'Command line, permissions, processes, log analysis', 20, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=1), 'Windows Security Basics', 'Active Directory, registry, Group Policy, event logs', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=2), 'Cryptography', 'Symmetric/asymmetric encryption, hashing, PKI, TLS/SSL', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=2), 'OWASP Top 10', 'Web vulnerabilities: SQL injection, XSS, CSRF, SSRF', 25, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=2), 'Security Frameworks', 'NIST, ISO 27001, CIS controls, threat modeling', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=3), 'Penetration Testing Basics', 'Methodology, Kali Linux, reconnaissance, scanning', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=3), 'Web App Pentesting', 'Burp Suite, OWASP, web vulns exploitation', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=3), 'Network Penetration', 'Nmap, Metasploit, privilege escalation, post-exploitation', 25, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=4), 'SOC Operations', 'SIEM (Splunk/ELK), alert triage, threat hunting', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=4), 'Incident Response', 'IR lifecycle, forensics, malware analysis, containment', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=4), 'Cloud Security', 'AWS/GCP security, IAM hardening, container security', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=5), 'CompTIA Security+ Prep', 'Domains, practice exams, key concepts', 30, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=5), 'CEH Certification Prep', 'Ethical hacking domains, lab practice', 30, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=6), 'CTF Challenges', 'HackTheBox, TryHackMe challenges, writeups', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=11 AND stage_order=6), 'Security Interview Questions', 'Scenario-based questions, technical depth', 20, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(11, 'Home Lab Setup', 'Virtual network lab with Kali, Windows, Linux VMs', 'BEGINNER', 'github.com/careerpath/homelab', '1 week'),
(11, 'Web App Pentesting Report', 'DVWA penetration test with full findings report', 'INTERMEDIATE', 'github.com/careerpath/pentest-report', '3 weeks'),
(11, 'CTF Competition', 'Solve 10 CTF challenges across HackTheBox/TryHackMe', 'ADVANCED', 'github.com/careerpath/ctf-solutions', '6 weeks');

-- ============================================================
-- TRACK 12: BLOCKCHAIN DEVELOPER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(12, 'Blockchain Fundamentals', 1, 'Distributed systems, consensus, cryptography basics'),
(12, 'Solidity Development', 2, 'Smart contracts, EVM, Remix, testing'),
(12, 'DeFi & Web3', 3, 'DeFi protocols, ERC standards, Web3.js/ethers.js'),
(12, 'Full Stack dApp', 4, 'Frontend for blockchain, IPFS, wallet integration'),
(12, 'Advanced Blockchain', 5, 'Layer 2, cross-chain, security auditing'),
(12, 'Interview Preparation', 6, 'Blockchain interview questions, DeFi concepts');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=1), 'Blockchain Basics', 'Distributed ledgers, blocks, hashing, consensus mechanisms', 15, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=1), 'Cryptography for Blockchain', 'Hash functions, asymmetric encryption, digital signatures', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=1), 'Ethereum & EVM', 'Ethereum architecture, gas, accounts, transactions', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=2), 'Solidity Basics', 'Data types, functions, visibility, events, mappings', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=2), 'Smart Contract Patterns', 'Ownable, upgradeable, factory, proxy patterns', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=2), 'Hardhat & Foundry Testing', 'Unit tests for contracts, mocking, coverage', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=3), 'ERC Standards', 'ERC-20, ERC-721 (NFT), ERC-1155, ERC-4626', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=3), 'DeFi Protocols', 'AMMs (Uniswap), lending (Aave), yield farming', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=3), 'Web3.js & ethers.js', 'Connecting frontend to blockchain, wallet interaction', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=4), 'IPFS & Decentralized Storage', 'Content addressing, IPFS nodes, Filecoin, NFT storage', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=4), 'dApp Frontend with React', 'MetaMask integration, wallet connect, transaction UI', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=5), 'Layer 2 Solutions', 'Rollups, Polygon, Arbitrum, zkEVM basics', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=5), 'Smart Contract Security Audit', 'Reentrancy, flash loan attacks, audit methodology', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=6), 'Blockchain Interview Questions', 'Consensus, Solidity, DeFi, Web3 concepts', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=12 AND stage_order=6), 'DeFi Case Studies', 'Protocol analysis, tokenomics, governance', 15, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(12, 'ERC-20 Token', 'Custom token with minting, burning, and governance', 'INTERMEDIATE', 'github.com/careerpath/erc20-token', '2 weeks'),
(12, 'NFT Marketplace', 'ERC-721 marketplace with IPFS metadata and React frontend', 'ADVANCED', 'github.com/careerpath/nft-marketplace', '8 weeks'),
(12, 'DeFi Lending Protocol', 'Simple lending/borrowing with collateral and liquidation', 'ADVANCED', 'github.com/careerpath/defi-lending', '10 weeks');

-- ============================================================
-- TRACK 13: CLOUD ENGINEER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(13, 'Cloud Fundamentals', 1, 'Cloud concepts, service models, AWS/GCP/Azure overview'),
(13, 'Core AWS Services', 2, 'EC2, S3, RDS, VPC, IAM, Route53'),
(13, 'Infrastructure as Code', 3, 'Terraform, CloudFormation, Ansible'),
(13, 'Containers & Kubernetes', 4, 'Docker, EKS, GKE, AKS, Helm'),
(13, 'Advanced Cloud Architecture', 5, 'Serverless, microservices, cost optimization'),
(13, 'Interview Preparation', 6, 'Cloud architecture design, certifications, interview prep');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=1), 'Cloud Concepts', 'IaaS, PaaS, SaaS, shared responsibility, pricing models', 10, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=1), 'Networking in Cloud', 'VPC, subnets, route tables, NAT, peering', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=1), 'Linux & Shell for Cloud', 'SSH, bash, automation, user management', 12, 'BEGINNER', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=2), 'AWS EC2 & S3', 'Instance types, AMIs, auto-scaling, S3 buckets, policies', 20, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=2), 'AWS Databases', 'RDS, DynamoDB, ElastiCache, Aurora', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=2), 'AWS IAM & Security', 'Users, roles, policies, MFA, CloudTrail', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=2), 'AWS Lambda & Serverless', 'Functions, triggers, SAM, serverless patterns', 20, 'INTERMEDIATE', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=3), 'Terraform', 'HCL, state management, modules, workspaces, backend', 25, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=3), 'CloudFormation & CDK', 'Templates, stacks, change sets, AWS CDK', 20, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=4), 'Docker for Cloud', 'Images, ECR/GCR, multi-stage, security scanning', 15, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=4), 'AWS EKS', 'Managed Kubernetes, node groups, ALB ingress, autoscaling', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=4), 'Service Mesh', 'Istio, AWS App Mesh, traffic management, observability', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=5), 'Serverless Architecture', 'Event-driven, Step Functions, SQS, SNS, EventBridge', 25, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=5), 'Cloud Cost Optimization', 'Reserved instances, spot, rightsizing, tagging', 15, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=5), 'Observability', 'CloudWatch, Datadog, X-Ray, distributed tracing', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=6), 'AWS Solutions Architect Prep', 'SAA-C03 domains, practice exams, whitepapers', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=13 AND stage_order=6), 'Cloud Architecture Interview', 'Design patterns, trade-offs, failure scenarios', 25, 'ADVANCED', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(13, '3-Tier AWS Architecture', 'VPC, EC2, RDS, ALB, auto-scaling group with Terraform', 'INTERMEDIATE', 'github.com/careerpath/aws-3tier', '3 weeks'),
(13, 'Serverless API on AWS', 'Lambda + API Gateway + DynamoDB + Cognito', 'INTERMEDIATE', 'github.com/careerpath/serverless-api', '3 weeks'),
(13, 'Multi-Region Disaster Recovery', 'Active-active multi-region setup with Route53 failover', 'ADVANCED', 'github.com/careerpath/dr-setup', '8 weeks');

-- ============================================================
-- TRACK 14: GAME DEVELOPER
-- ============================================================
INSERT INTO roadmap_stages (career_track_id, stage_name, stage_order, description) VALUES
(14, 'Programming Foundation', 1, 'C# programming and game design basics'),
(14, 'Unity Core', 2, 'Unity Editor, GameObjects, components, physics'),
(14, 'Game Mechanics', 3, '2D/3D games, animation, UI, audio'),
(14, 'Advanced Unity', 4, 'Multiplayer, shaders, performance optimization'),
(14, 'Game Publishing', 5, 'Build pipeline, app stores, monetization'),
(14, 'Interview Preparation', 6, 'Game dev interview questions, portfolio');

INSERT INTO roadmap_topics (stage_id, topic_name, description, estimated_hours, difficulty, display_order) VALUES
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=1), 'C# Fundamentals', 'Variables, OOP, delegates, events, LINQ', 20, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=1), 'Game Design Principles', 'Game loops, mechanics, level design, UX', 12, 'BEGINNER', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=2), 'Unity Editor & Interface', 'Scene view, hierarchy, inspector, asset store', 10, 'BEGINNER', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=2), 'GameObjects & Components', 'Transform, Rigidbody, Colliders, scripting', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=2), 'Physics & Movement', '2D/3D physics, character controller, NavMesh', 20, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=3), '2D Game Development', 'Sprites, Tilemaps, 2D physics, platformer mechanics', 25, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=3), 'Animation System', 'Animator, animation clips, blend trees, IK', 20, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=3), 'UI & HUD Design', 'Canvas, UI components, health bars, menus', 15, 'INTERMEDIATE', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=3), 'Audio & Sound Design', 'AudioSource, AudioMixer, spatial audio, SFX', 10, 'BEGINNER', 4),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=4), 'Multiplayer with Netcode', 'Unity Netcode, NGO, lobbies, server-client', 30, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=4), 'Shaders & VFX', 'Shader Graph, particle systems, URP/HDRP', 25, 'ADVANCED', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=4), 'Game Optimization', 'Profiler, batching, LODs, memory management', 20, 'ADVANCED', 3),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=5), 'Build & Platform Deployment', 'Android/iOS/PC builds, platform settings', 12, 'INTERMEDIATE', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=5), 'Monetization & Analytics', 'AdMob, IAP, Unity Analytics, retention strategies', 12, 'INTERMEDIATE', 2),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=6), 'Game Dev Interview Questions', 'C#, Unity, algorithms, design patterns in games', 20, 'ADVANCED', 1),
((SELECT id FROM roadmap_stages WHERE career_track_id=14 AND stage_order=6), 'Game Portfolio Review', 'GitHub game repos, itch.io, playable demos', 15, 'INTERMEDIATE', 2);

INSERT INTO roadmap_projects (career_track_id, title, description, difficulty, github_reference, expected_duration) VALUES
(14, 'Pong Clone', 'Classic Pong game with 2-player mode and score tracking', 'BEGINNER', 'github.com/careerpath/unity-pong', '1 week'),
(14, '2D Platformer', 'Side-scrolling platformer with enemies, coins, and levels', 'INTERMEDIATE', 'github.com/careerpath/platformer-2d', '4 weeks'),
(14, '3D Survival Game', 'First-person survival with crafting, inventory, and day/night cycle', 'ADVANCED', 'github.com/careerpath/survival-3d', '10 weeks'),
(14, 'Multiplayer Shooter', 'Online multiplayer game with Unity Netcode', 'ADVANCED', 'github.com/careerpath/multiplayer-fps', '12 weeks');

-- ============================================================
-- SAMPLE ASSESSMENTS (key topics)
-- ============================================================
INSERT INTO assessments (topic_id, title, description, type, passing_score, total_questions, questions_bank_json)
SELECT id, 'Java Basics Assessment', 'Test your understanding of Java fundamentals', 'QUIZ', 70, 10,
'[{"q":"What is the output of System.out.println(10/3)?","a":"3","options":["3","3.33","3.0","Error"]},{"q":"Which of these is not a primitive type?","a":"String","options":["int","String","boolean","double"]}]'
FROM roadmap_topics WHERE topic_name = 'Java Basics' LIMIT 1;

INSERT INTO assessments (topic_id, title, description, type, passing_score, total_questions, questions_bank_json)
SELECT id, 'OOP Concepts Assessment', 'Test your understanding of Object Oriented Programming', 'QUIZ', 70, 10,
'[{"q":"Which OOP principle is demonstrated by method overriding?","a":"Polymorphism","options":["Encapsulation","Inheritance","Polymorphism","Abstraction"]}]'
FROM roadmap_topics WHERE topic_name = 'OOP Concepts' LIMIT 1;

INSERT INTO assessments (topic_id, title, description, type, passing_score, total_questions, questions_bank_json)
SELECT id, 'Python Basics Assessment', 'Test your Python programming skills', 'QUIZ', 70, 10,
'[{"q":"What is the output of type([])?","a":"<class list>","options":["<class list>","<class tuple>","list","array"]}]'
FROM roadmap_topics WHERE topic_name = 'Python Basics' LIMIT 1;

INSERT INTO assessments (topic_id, title, description, type, passing_score, total_questions, questions_bank_json)
SELECT id, 'React Fundamentals Assessment', 'Test your React knowledge', 'QUIZ', 70, 10,
'[{"q":"What hook is used for side effects in React?","a":"useEffect","options":["useState","useEffect","useContext","useRef"]}]'
FROM roadmap_topics WHERE topic_name = 'React Fundamentals' LIMIT 1;

INSERT INTO assessments (topic_id, title, description, type, passing_score, total_questions, questions_bank_json)
SELECT id, 'Docker Assessment', 'Test your Docker and containerization knowledge', 'QUIZ', 70, 10,
'[{"q":"Which command builds a Docker image?","a":"docker build","options":["docker build","docker run","docker pull","docker create"]}]'
FROM roadmap_topics WHERE topic_name = 'Docker & Containerization' LIMIT 1;

-- ============================================================
-- PROJECT REQUIREMENTS (linking topics to projects)
-- ============================================================
-- Java Full Stack: Student Management System requires Java Basics + OOP
INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Student Management System' AND t.topic_name = 'Java Basics' LIMIT 1;

INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Student Management System' AND t.topic_name = 'OOP Concepts' LIMIT 1;

-- Library Management System requires Java Collections + Spring Boot
INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Library Management System' AND t.topic_name = 'Java Collections' LIMIT 1;

INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Library Management System' AND t.topic_name = 'Spring Boot' LIMIT 1;

INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Library Management System' AND t.topic_name = 'REST API Development' LIMIT 1;

-- E-Commerce Backend requires Spring Security + Spring Data JPA + REST API
INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'E-Commerce Backend' AND t.topic_name = 'Spring Security & JWT' LIMIT 1;

INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'E-Commerce Backend' AND t.topic_name = 'Spring Data JPA & Hibernate' LIMIT 1;

-- Portfolio Website requires HTML5 + CSS3
INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Portfolio Website' AND t.topic_name = 'HTML5 Fundamentals' LIMIT 1;

INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Portfolio Website' AND t.topic_name = 'CSS3 & Styling' LIMIT 1;

-- Weather App requires React Fundamentals
INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Weather App' AND t.topic_name = 'React Fundamentals' LIMIT 1;

-- Dockerized Web App requires Docker Deep Dive
INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Dockerized Web App' AND t.topic_name = 'Docker Deep Dive' LIMIT 1;

INSERT INTO roadmap_project_requirements (project_id, topic_id)
SELECT p.id, t.id FROM roadmap_projects p, roadmap_topics t
WHERE p.title = 'Dockerized Web App' AND t.topic_name = 'Docker Compose' LIMIT 1;
