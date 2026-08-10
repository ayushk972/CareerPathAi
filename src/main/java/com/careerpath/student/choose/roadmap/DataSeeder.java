package com.careerpath.student.choose.roadmap;

import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.repository.JobRepository;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.resource.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CareerTrackRepository careerTrackRepository;
    private final RoadmapStageRepository stageRepository;
    private final RoadmapTopicRepository topicRepository;
    private final LearningResourceRepository learningResourceRepository;
    private final RoadmapProjectRepository roadmapProjectRepository;
    private final TopicDependencyRepository topicDependencyRepository;
    private final JobRepository jobRepository;
    private final AssessmentRepository assessmentRepository;
    private final SkillRepository skillRepository;
    private final ResourceRepository resourceRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        try {
            System.out.println("Ensuring columns in jobs table are of type TEXT/VARCHAR(2048)...");
            jdbcTemplate.execute("ALTER TABLE jobs MODIFY COLUMN description TEXT");
            jdbcTemplate.execute("ALTER TABLE jobs MODIFY COLUMN required_skills TEXT");
            jdbcTemplate.execute("ALTER TABLE jobs MODIFY COLUMN apply_link VARCHAR(2048)");
            jdbcTemplate.execute("ALTER TABLE profiles MODIFY COLUMN skills TEXT");
        } catch (Exception e) {
            System.err.println("Could not alter jobs table columns: " + e.getMessage());
        }

        System.out.println("====== STARTING ROADMAP DATA SEEDING (PHASE 2) ======");
        
        seedJavaFullStack();
        seedPythonFullStack();
        seedFrontendDeveloper();
        seedBackendDeveloper();
        seedDevOpsEngineer();
        seedDataScientist();
        seedAiMlEngineer();
        seedPythonWithAiMl();
        seedAndroidDeveloper();
        seedFlutterDeveloper();
        seedCybersecurityEngineer();
        seedBlockchainDeveloper();
        seedCloudEngineer();
        seedGameDeveloper();

        seedJobs();
        seedAssessments();
        seedSkillsAndTrackMappings();
        seedGeneralResources();
        seedDefaultResourcesForAllTopics();

        System.out.println("====== ROADMAP DATA SEEDING COMPLETED (PHASE 2) ======");
    }

    private CareerTrack createTrack(String name, String description, String icon, int duration, DemandLevel demand) {
        if (careerTrackRepository.existsByName(name)) {
            System.out.println("Career Track '" + name + "' already exists. Skipping.");
            return null;
        }
        System.out.println("Creating Career Track: " + name);
        CareerTrack track = CareerTrack.builder()
                .name(name)
                .description(description)
                .icon(icon)
                .estimatedDurationMonths(duration)
                .demandLevel(demand)
                .build();
        return careerTrackRepository.save(track);
    }

    private Map<String, RoadmapStage> createStages(CareerTrack track) {
        Map<String, RoadmapStage> stageMap = new HashMap<>();
        String[] stageNames = {"Foundation", "Core Skills", "Advanced Skills", "Projects", "Interview Preparation", "Job Ready"};
        String[] descriptions = {
            "Build the fundamental programming and computer science knowledge required for this track.",
            "Learn the core frameworks, libraries, databases, and technologies used daily by professionals.",
            "Master advanced concepts, system architectures, cloud platforms, and engineering patterns.",
            "Apply your knowledge to build real-world end-to-end projects with industry-standard features.",
            "Prepare for technical interviews with dedicated practice questions, mock rounds, and system design.",
            "Final steps to land a job including resume optimization, portfolio hosting, and job search strategies."
        };

        for (int i = 0; i < stageNames.length; i++) {
            RoadmapStage stage = RoadmapStage.builder()
                    .careerTrack(track)
                    .stageName(stageNames[i])
                    .stageOrder(i + 1)
                    .description(descriptions[i])
                    .build();
            stage = stageRepository.save(stage);
            stageMap.put(stageNames[i], stage);
        }
        return stageMap;
    }

    private RoadmapTopic createTopic(RoadmapStage stage, String name, String desc, int hours, Difficulty diff, int displayOrder) {
        RoadmapTopic topic = RoadmapTopic.builder()
                .stage(stage)
                .topicName(name)
                .description(desc)
                .estimatedHours(hours)
                .difficulty(diff)
                .displayOrder(displayOrder)
                .build();
        return topicRepository.save(topic);
    }

    private void createResource(RoadmapTopic topic, String title, RoadmapResourceType type, String url, String duration, Difficulty diff, boolean isFree, String platform) {
        LearningResource resource = LearningResource.builder()
                .topic(topic)
                .title(title)
                .type(type)
                .url(url)
                .duration(duration)
                .difficulty(diff)
                .isFree(isFree)
                .platform(platform)
                .build();
        learningResourceRepository.save(resource);
    }

    private void addDependency(Map<String, RoadmapTopic> topicMap, String topicName, String prerequisiteName) {
        RoadmapTopic topic = topicMap.get(topicName);
        RoadmapTopic prereq = topicMap.get(prerequisiteName);
        if (topic != null && prereq != null) {
            TopicDependency dep = TopicDependency.builder()
                    .topic(topic)
                    .prerequisiteTopic(prereq)
                    .build();
            topicDependencyRepository.save(dep);
        }
    }

    private void createProject(CareerTrack track, String title, String desc, Difficulty diff, String duration, String github, List<RoadmapTopic> requiredTopics) {
        RoadmapProject project = RoadmapProject.builder()
                .careerTrack(track)
                .title(title)
                .description(desc)
                .difficulty(diff)
                .expectedDuration(duration)
                .githubReference(github)
                .requiredTopics(requiredTopics)
                .build();
        roadmapProjectRepository.save(project);
    }

    private void seedJavaFullStack() {
        CareerTrack track = createTrack("Java Full Stack", "Master frontend and backend development with Java, Spring Boot, React, and SQL database systems.", "☕", 9, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Java Basics", createTopic(f, "Java Basics", "Java syntax, variables, data types, and control flow.", 20, Difficulty.BEGINNER, 1));
        topics.put("OOP Principles", createTopic(f, "OOP Principles", "Inheritance, polymorphism, encapsulation, and abstraction.", 25, Difficulty.BEGINNER, 2));
        topics.put("Java Collections", createTopic(f, "Java Collections", "List, Set, Map, and queues in Java.", 15, Difficulty.BEGINNER, 3));
        topics.put("Git & GitHub", createTopic(f, "Git & GitHub", "Version control, branching, merging, and remote hosting.", 10, Difficulty.BEGINNER, 4));
        topics.put("Software Dev Lifecycle", createTopic(f, "Software Dev Lifecycle", "Introduction to Agile methodology, Scrum, and development lifecycle stages.", 10, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("MySQL Databases", createTopic(c, "MySQL Databases", "SQL queries, joins, indexing, and database design.", 25, Difficulty.INTERMEDIATE, 1));
        topics.put("Spring Boot Basics", createTopic(c, "Spring Boot Basics", "Dependency injection and Spring project setup.", 35, Difficulty.INTERMEDIATE, 2));
        topics.put("Spring Data JPA", createTopic(c, "Spring Data JPA", "Object-relational mapping, repositories, and JPQL.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("RESTful APIs", createTopic(c, "RESTful APIs", "HTTP endpoints, request/response models, and status codes.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Spring MVC & Web", createTopic(c, "Spring MVC & Web", "Model-View-Controller patterns, view resolvers, and web request filters.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Spring Security", createTopic(a, "Spring Security", "Authentication, authorization, JWT tokens, and OAuth2.", 30, Difficulty.ADVANCED, 1));
        topics.put("Microservices", createTopic(a, "Microservices", "Service discovery, API gateways, and distributed config.", 40, Difficulty.ADVANCED, 2));
        topics.put("Docker & Containers", createTopic(a, "Docker & Containers", "Containerization concepts, writing Dockerfiles.", 15, Difficulty.INTERMEDIATE, 3));
        topics.put("React Frontend", createTopic(a, "React Frontend", "Integrating Spring Boot APIs with a React.js interface.", 35, Difficulty.INTERMEDIATE, 4));
        topics.put("Spring Cloud Gateway", createTopic(a, "Spring Cloud Gateway", "API routing, security filters, rate-limiting at gateway level.", 25, Difficulty.ADVANCED, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Project Architecture", createTopic(p, "Project Architecture", "System design, monolithic vs microservice layouts.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Database Design", createTopic(p, "Database Design", "Database schema planning and optimization for projects.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Testing Java Apps", createTopic(p, "Testing Java Apps", "Unit and integration tests using JUnit and Mockito.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("CI/CD Deployment", createTopic(p, "CI/CD Deployment", "Automating pipelines with GitHub Actions.", 20, Difficulty.ADVANCED, 4));
        topics.put("API Testing & Postman", createTopic(p, "API Testing & Postman", "Writing contract tests, environment files, and automating collections in Postman.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Java Concurrency", createTopic(ip, "Java Concurrency", "Threads, executor services, and locks.", 25, Difficulty.ADVANCED, 1));
        topics.put("Spring Boot Q&A", createTopic(ip, "Spring Boot Q&A", "Common framework conceptual interview questions.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("System Design Basics", createTopic(ip, "System Design Basics", "Scalability, caching, and load balancers.", 30, Difficulty.ADVANCED, 3));
        topics.put("Data Structures Practice", createTopic(ip, "Data Structures Practice", "Solving array, string, and list DSA problems.", 35, Difficulty.INTERMEDIATE, 4));
        topics.put("System Design Cases", createTopic(ip, "System Design Cases", "Mock case studies of systems like URL shorteners and notification engines.", 20, Difficulty.ADVANCED, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Resume Optimization", createTopic(jr, "Resume Optimization", "Technical resume creation and tailoring.", 10, Difficulty.BEGINNER, 1));
        topics.put("Portfolio Building", createTopic(jr, "Portfolio Building", "Showcasing projects on GitHub with high-quality READMEs.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("LinkedIn Setup", createTopic(jr, "LinkedIn Setup", "Recruiter optimization and networking strategies.", 8, Difficulty.BEGINNER, 3));
        topics.put("Mock Interviews", createTopic(jr, "Mock Interviews", "Practicing soft skills and developer interviews.", 15, Difficulty.ADVANCED, 4));
        topics.put("Salary Negotiation", createTopic(jr, "Salary Negotiation", "Techniques for navigating job offers and negotiation protocols.", 5, Difficulty.BEGINNER, 5));

        createResource(topics.get("Java Basics"), "Java Tutorial for Beginners", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=grEKMHGYyns", "2.5 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Spring Boot Basics"), "Spring Boot Full Course", RoadmapResourceType.COURSE, "https://www.udemy.com/course/spring-boot-basics/", "12 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "OOP Principles", "Java Basics");
        addDependency(topics, "Spring Boot Basics", "OOP Principles");
        addDependency(topics, "Spring Data JPA", "Spring Boot Basics");

        createProject(track, "E-Commerce REST API", "A complete e-commerce backend API with order management and JWT authentication.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/ecommerce-api", Arrays.asList(topics.get("Spring Boot Basics"), topics.get("Spring Data JPA"), topics.get("RESTful APIs")));
        createProject(track, "Task Board System", "A full-stack React and Spring Boot task management board with drag-and-drop support.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/task-board", Arrays.asList(topics.get("Spring Boot Basics"), topics.get("React Frontend")));
        createProject(track, "Microservice Chat Service", "A scalable messaging engine utilizing Spring Cloud microservices and WebSocket endpoints.", Difficulty.ADVANCED, "4 weeks", "https://github.com/example/chat-service", Arrays.asList(topics.get("Microservices"), topics.get("Docker & Containers")));
    }

    private void seedPythonFullStack() {
        CareerTrack track = createTrack("Python Full Stack", "Build end-to-end web applications using Python, Django, Flask, React, and PostgreSQL.", "🐍", 8, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Python Programming", createTopic(f, "Python Programming", "Introduction to Python syntax, functions, and control flow.", 20, Difficulty.BEGINNER, 1));
        topics.put("OOP in Python", createTopic(f, "OOP in Python", "Classes, inheritance, and magic methods in Python.", 22, Difficulty.BEGINNER, 2));
        topics.put("DSA in Python", createTopic(f, "DSA in Python", "Core algorithms and data structures using Python lists and dicts.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("Git & Version Control", createTopic(f, "Git & Version Control", "Git fundamentals, branching, and team workflows.", 10, Difficulty.BEGINNER, 4));
        topics.put("Python Virtual Envs", createTopic(f, "Python Virtual Envs", "Managing packages with pip, venv, and poetry config.", 8, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Django Fundamentals", createTopic(c, "Django Fundamentals", "Django models, views, templates, and routing.", 35, Difficulty.INTERMEDIATE, 1));
        topics.put("PostgreSQL", createTopic(c, "PostgreSQL", "Database installation, setup, SQL, and Django ORM integration.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("FastAPI & REST", createTopic(c, "FastAPI & REST", "Asynchronous API development with FastAPI and Pydantic.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("Flask Framework", createTopic(c, "Flask Framework", "Lightweight backend development with Flask.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("API Security & OAuth2", createTopic(c, "API Security & OAuth2", "Implementing JWT, secure cookie storage, and social auth in Django/FastAPI.", 22, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Celery & Redis", createTopic(a, "Celery & Redis", "Asynchronous task queues, background workers, and caching.", 25, Difficulty.ADVANCED, 1));
        topics.put("Docker & Deployment", createTopic(a, "Docker & Deployment", "Containerizing Python apps and setting up production servers.", 20, Difficulty.ADVANCED, 2));
        topics.put("React.js Integration", createTopic(a, "React.js Integration", "Connecting Python REST APIs to a frontend React app.", 35, Difficulty.INTERMEDIATE, 3));
        topics.put("CI/CD with Python", createTopic(a, "CI/CD with Python", "GitHub Actions pipeline for linting, testing, and deploying.", 20, Difficulty.ADVANCED, 4));
        topics.put("Gunicorn & Nginx", createTopic(a, "Gunicorn & Nginx", "Configuring WSGI/ASGI servers and setting up Nginx as reverse proxy.", 18, Difficulty.ADVANCED, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("SaaS Architecture", createTopic(p, "SaaS Architecture", "Multi-tenancy, billing integrations, and API rate-limiting.", 25, Difficulty.ADVANCED, 1));
        topics.put("Django Channels", createTopic(p, "Django Channels", "WebSockets and real-time features in Django.", 25, Difficulty.ADVANCED, 2));
        topics.put("Pytest & Testing", createTopic(p, "Pytest & Testing", "Unit and integration testing for APIs using Pytest.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Caching Strategies", createTopic(p, "Caching Strategies", "Redis caching patterns for database queries.", 15, Difficulty.ADVANCED, 4));
        topics.put("Testing Mock APIs", createTopic(p, "Testing Mock APIs", "Mocking third-party requests and API responses in tests.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Python Internals", createTopic(ip, "Python Internals", "GIL, memory management, and advanced decorators.", 20, Difficulty.ADVANCED, 1));
        topics.put("Django Interview Prep", createTopic(ip, "Django Interview Prep", "Common framework gotchas, middleware, and signals.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("System Design in Python", createTopic(ip, "System Design in Python", "Designing scalable services with Python.", 30, Difficulty.ADVANCED, 3));
        topics.put("DSA Coding Challenges", createTopic(ip, "DSA Coding Challenges", "Solving interview problems on Leetcode using Python.", 30, Difficulty.INTERMEDIATE, 4));
        topics.put("Algorithms Python Practice", createTopic(ip, "Algorithms Python Practice", "Solving graph search and dynamic programming problems in Python.", 25, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Technical Portfolio", createTopic(jr, "Technical Portfolio", "Structuring clean code portfolios on GitHub.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Resume & LinkedIn", createTopic(jr, "Resume & LinkedIn", "Tailoring resumes and optimizing online presence.", 10, Difficulty.BEGINNER, 2));
        topics.put("Mock Interviews Prep", createTopic(jr, "Mock Interviews Prep", "Answering behavior and technical questions.", 15, Difficulty.ADVANCED, 3));
        topics.put("Freelancing & Job hunt", createTopic(jr, "Freelancing & Job hunt", "Navigating job boards and applying for roles.", 10, Difficulty.BEGINNER, 4));
        topics.put("Salary Negotiation Python", createTopic(jr, "Salary Negotiation Python", "Handling multiple offers and calculating total compensation.", 5, Difficulty.BEGINNER, 5));

        createResource(topics.get("Python Programming"), "Python for Beginners", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=_uQrJ0TkZlc", "6 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Django Fundamentals"), "Django Web Framework Course", RoadmapResourceType.COURSE, "https://www.udemy.com/course/django-python/", "18 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "OOP in Python", "Python Programming");
        addDependency(topics, "Django Fundamentals", "OOP in Python");
        addDependency(topics, "Django Fundamentals", "PostgreSQL");

        createProject(track, "Real-time Chat Application", "A chat platform with room creation using Django Channels and WebSockets.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/python-chat", Arrays.asList(topics.get("Django Fundamentals"), topics.get("Django Channels")));
        createProject(track, "SaaS Management Dashboard", "A Django SaaS backend with Stripe integration, multi-tenant billing, and React frontend.", Difficulty.ADVANCED, "4 weeks", "https://github.com/example/saas-dashboard", Arrays.asList(topics.get("Django Fundamentals"), topics.get("SaaS Architecture"), topics.get("React.js Integration")));
        createProject(track, "FastAPI Blogging Engine", "An asynchronous RESTful API for blogging using FastAPI, PostgreSQL, and Pytest.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/fastapi-blog", Arrays.asList(topics.get("FastAPI & REST"), topics.get("PostgreSQL"), topics.get("Pytest & Testing")));
    }

    private void seedFrontendDeveloper() {
        CareerTrack track = createTrack("Frontend Developer", "Create beautiful, interactive, and responsive user interfaces with HTML, CSS, JavaScript, React, and Tailwind.", "💻", 6, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("HTML5 & CSS3", createTopic(f, "HTML5 & CSS3", "Semantic markup, CSS selectors, box model, and layouts.", 15, Difficulty.BEGINNER, 1));
        topics.put("Responsive Design", createTopic(f, "Responsive Design", "Flexbox, Grid, media queries, and mobile-first approach.", 15, Difficulty.BEGINNER, 2));
        topics.put("JavaScript Basics", createTopic(f, "JavaScript Basics", "DOM manipulation, variables, functions, and events.", 25, Difficulty.BEGINNER, 3));
        topics.put("Git & GitHub Tools", createTopic(f, "Git & GitHub Tools", "Basic version control and hosting portfolios on GitHub.", 10, Difficulty.BEGINNER, 4));
        topics.put("Web Browser Internals", createTopic(f, "Web Browser Internals", "How browsers render pages, DOM trees, style calculations, paint.", 10, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Advanced JavaScript", createTopic(c, "Advanced JavaScript", "ES6+ syntax, asynchronous JS, promises, and fetch API.", 30, Difficulty.INTERMEDIATE, 1));
        topics.put("Tailwind CSS", createTopic(c, "Tailwind CSS", "Utility-first styling framework and responsive workflows.", 15, Difficulty.BEGINNER, 2));
        topics.put("React.js Core", createTopic(c, "React.js Core", "JSX, components, props, state, hooks, and lifecycle.", 40, Difficulty.INTERMEDIATE, 3));
        topics.put("React State Management", createTopic(c, "React State Management", "Context API, Redux Toolkit, and third-party stores.", 25, Difficulty.INTERMEDIATE, 4));
        topics.put("SASS & CSS Modules", createTopic(c, "SASS & CSS Modules", "CSS variables, nesting, modular styles, and utility structures.", 15, Difficulty.BEGINNER, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Next.js Framework", createTopic(a, "Next.js Framework", "Server-side rendering, static generation, and API routes.", 35, Difficulty.ADVANCED, 1));
        topics.put("TypeScript", createTopic(a, "TypeScript", "Static typing, interfaces, generics, and React integration.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Web Performance", createTopic(a, "Web Performance", "Lazy loading, code splitting, asset optimization.", 20, Difficulty.ADVANCED, 3));
        topics.put("Frontend Testing", createTopic(a, "Frontend Testing", "Writing unit and component tests with Jest and React Testing Library.", 20, Difficulty.ADVANCED, 4));
        topics.put("State Machines & XState", createTopic(a, "State Machines & XState", "Managing complex UI workflow states using finite state machines.", 20, Difficulty.ADVANCED, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("UI Component Architecture", createTopic(p, "UI Component Architecture", "Building reusable, accessible component libraries.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("State Design for UI", createTopic(p, "State Design for UI", "Managing global client-side and server-side state (React Query).", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Single Page Applications", createTopic(p, "Single Page Applications", "Routing, nested layouts, and page transitions.", 15, Difficulty.INTERMEDIATE, 3));
        topics.put("Server-Side Rendering Dev", createTopic(p, "Server-Side Rendering Dev", "Architecting Next.js applications for deployment.", 20, Difficulty.ADVANCED, 4));
        topics.put("Build Tools & Vite", createTopic(p, "Build Tools & Vite", "Configuring bundlers, transpilers, and optimizing asset outputs.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("JS Closures & Prototypes", createTopic(ip, "JS Closures & Prototypes", "Understanding scope, hoisting, closures, and the event loop.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("React Optimizations Qs", createTopic(ip, "React Optimizations Qs", "Profiling, memoization, and rendering optimization.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Frontend Coding challenges", createTopic(ip, "Frontend Coding challenges", "Creating interactive widgets under time pressure.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("Web Security Basics", createTopic(ip, "Web Security Basics", "XSS, CSRF, CORS, and HTTPS security headers.", 15, Difficulty.ADVANCED, 4));
        topics.put("JS Event Loop Exercises", createTopic(ip, "JS Event Loop Exercises", "Tracing microtasks, macrotasks, and rendering pipeline sequence.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Portfolio Optimization", createTopic(jr, "Portfolio Optimization", "Building personal brands, hosting on Vercel/Netlify.", 15, Difficulty.BEGINNER, 1));
        topics.put("Resume Crafting Frontend", createTopic(jr, "Resume Crafting Frontend", "Drafting resumes emphasizing UI/UX capabilities.", 10, Difficulty.BEGINNER, 2));
        topics.put("LinkedIn & Applications", createTopic(jr, "LinkedIn & Applications", "Applying for frontend roles, networking with designers.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Interviews Frontend", createTopic(jr, "Mock Interviews Frontend", "Participating in mockup technical interviews.", 15, Difficulty.ADVANCED, 4));
        topics.put("Freelancing Basics", createTopic(jr, "Freelancing Basics", "Setting up Upwork/Fiverr accounts, writing pitch proposals.", 10, Difficulty.BEGINNER, 5));

        createResource(topics.get("HTML5 & CSS3"), "HTML & CSS Full Course", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=mU6anWqZJcc", "11 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("React.js Core"), "React JS Complete Tutorial", RoadmapResourceType.COURSE, "https://www.udemy.com/course/react-the-complete-guide-incl-redux/", "40 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "JavaScript Basics", "HTML5 & CSS3");
        addDependency(topics, "Advanced JavaScript", "JavaScript Basics");
        addDependency(topics, "React.js Core", "Advanced JavaScript");
        addDependency(topics, "React State Management", "React.js Core");

        createProject(track, "Interactive Kanban Board", "A drag-and-drop task board with persistent local storage built in React and Tailwind.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/react-kanban", Arrays.asList(topics.get("React.js Core"), topics.get("Tailwind CSS")));
        createProject(track, "E-Commerce Frontend UI", "A complete shopping website with shopping cart, filter components, and checkout page utilizing Context API.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/shop-ui", Arrays.asList(topics.get("React.js Core"), topics.get("React State Management"), topics.get("Tailwind CSS")));
        createProject(track, "Next.js Dev Blog", "A static blog generated from Markdown files, optimized for SEO, deployed on Vercel.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/nextjs-blog", Arrays.asList(topics.get("Next.js Framework"), topics.get("TypeScript"), topics.get("Web Performance")));
    }

    private void seedBackendDeveloper() {
        CareerTrack track = createTrack("Backend Developer", "Design robust APIs, databases, caching mechanisms, system architectures, and security integrations.", "⚙️", 8, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Node.js Basics", createTopic(f, "Node.js Basics", "JavaScript on the server, NPM, modules, and event loop.", 20, Difficulty.BEGINNER, 1));
        topics.put("OOP Fundamentals", createTopic(f, "OOP Fundamentals", "Inheritance, encapsulation, design patterns, and SOLID.", 20, Difficulty.BEGINNER, 2));
        topics.put("Data Structures in Backend", createTopic(f, "Data Structures in Backend", "Arrays, hash tables, stacks, and algorithms.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("HTTP & Networking", createTopic(f, "HTTP & Networking", "Protocols, DNS, headers, status codes, and HTTP methods.", 15, Difficulty.BEGINNER, 4));
        topics.put("Linux CLI basics", createTopic(f, "Linux CLI basics", "Introduction to Linux file management, user rights, and basic terminal utilities.", 15, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("SQL & NoSQL DBs", createTopic(c, "SQL & NoSQL DBs", "MySQL and MongoDB, indexing, modeling, and schema designs.", 30, Difficulty.INTERMEDIATE, 1));
        topics.put("Express.js APIs", createTopic(c, "Express.js APIs", "Routing, middleware, controllers, and REST design patterns.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("MVC Architecture", createTopic(c, "MVC Architecture", "Structuring backend code using Model-View-Controller pattern.", 15, Difficulty.INTERMEDIATE, 3));
        topics.put("Auth Mechanisms", createTopic(c, "Auth Mechanisms", "Sessions, JWT tokens, password hashing, and OAuth2.", 25, Difficulty.INTERMEDIATE, 4));
        topics.put("Database Migrations", createTopic(c, "Database Migrations", "Version control for databases, schema evolution management.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Redis Caching", createTopic(a, "Redis Caching", "In-memory database caching, rate-limiting, and session storage.", 20, Difficulty.ADVANCED, 1));
        topics.put("Message Brokers", createTopic(a, "Message Brokers", "Asynchronous messaging with RabbitMQ or Apache Kafka.", 30, Difficulty.ADVANCED, 2));
        topics.put("Backend Microservices", createTopic(a, "Backend Microservices", "Building distributed systems, API gateways, and IPC.", 35, Difficulty.ADVANCED, 3));
        topics.put("CI/CD & Cloud Launch", createTopic(a, "CI/CD & Cloud Launch", "Dockerizing backend and deploying to AWS/GCP.", 25, Difficulty.ADVANCED, 4));
        topics.put("WebSocket Communication", createTopic(a, "WebSocket Communication", "Building real-time bi-directional messaging with WebSockets.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("API Gateway Systems", createTopic(p, "API Gateway Systems", "Designing central hubs for microservice routing.", 20, Difficulty.ADVANCED, 1));
        topics.put("Distributed Logging", createTopic(p, "Distributed Logging", "Setting up central logging and telemetry.", 20, Difficulty.ADVANCED, 2));
        topics.put("Web Performance backend", createTopic(p, "Web Performance backend", "Connection pooling, database optimizations, clustering.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Testing API Endpoints", createTopic(p, "Testing API Endpoints", "Integration testing with Supertest, Jest, and Mocha.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("API documentation Swagger", createTopic(p, "API documentation Swagger", "Writing OpenAPI specs and building interactive Swagger documentation panels.", 10, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("System Design Q&A", createTopic(ip, "System Design Q&A", "Designing YouTube, Twitter, or URL shortener systems.", 35, Difficulty.ADVANCED, 1));
        topics.put("DB Normalization Qs", createTopic(ip, "DB Normalization Qs", "Normal forms, transactions, ACID, and CAP theorem.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Concurrency & Threads", createTopic(ip, "Concurrency & Threads", "Multithreading, event loop, and asynchronous behavior.", 20, Difficulty.ADVANCED, 3));
        topics.put("SQL Query Tuning", createTopic(ip, "SQL Query Tuning", "Optimizing queries, analyzing execution plans, indexing.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Data Modeling Exercises", createTopic(ip, "Data Modeling Exercises", "Designing data models for applications like flight-booking or hotels.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("GitHub Optimization backend", createTopic(jr, "GitHub Optimization backend", "Polishing project repository structures and commit logs.", 10, Difficulty.BEGINNER, 1));
        topics.put("Backend Developer Resume", createTopic(jr, "Backend Developer Resume", "Highlighting database, API, and cloud skills.", 10, Difficulty.BEGINNER, 2));
        topics.put("LinkedIn Outreach", createTopic(jr, "LinkedIn Outreach", "Strategies for reaching out to engineering managers.", 8, Difficulty.BEGINNER, 3));
        topics.put("Mock System Design", createTopic(jr, "Mock System Design", "Simulating whiteboard system design interviews.", 20, Difficulty.ADVANCED, 4));
        topics.put("Tech Networking", createTopic(jr, "Tech Networking", "Attending local meetups and building connections with developers.", 8, Difficulty.BEGINNER, 5));

        createResource(topics.get("Node.js Basics"), "Node.js Developer Course", RoadmapResourceType.COURSE, "https://www.udemy.com/course/the-complete-nodejs-developer-course-2/", "35 hours", Difficulty.INTERMEDIATE, false, "Udemy");
        createResource(topics.get("HTTP & Networking"), "HTTP Overview", RoadmapResourceType.DOCS, "https://developer.mozilla.org/en-US/docs/Web/HTTP/Overview", "2 hours", Difficulty.BEGINNER, true, "MDN Web Docs");

        addDependency(topics, "Express.js APIs", "Node.js Basics");
        addDependency(topics, "Express.js APIs", "HTTP & Networking");
        addDependency(topics, "Auth Mechanisms", "Express.js APIs");

        createProject(track, "API Gateway Routing Engine", "A reverse proxy and router with authentication middleware and rate limiting.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/api-gateway", Arrays.asList(topics.get("Express.js APIs"), topics.get("Auth Mechanisms"), topics.get("API Gateway Systems")));
        createProject(track, "Distributed Notification Platform", "A platform sending alerts via Email, SMS, Push, utilizing Kafka as a message broker.", Difficulty.ADVANCED, "4 weeks", "https://github.com/example/notification-service", Arrays.asList(topics.get("Node.js Basics"), topics.get("Message Brokers")));
        createProject(track, "Cloud Storage API", "A file-hosting REST API utilizing MongoDB for metadata and AWS S3 for storage assets.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/cloud-storage-api", Arrays.asList(topics.get("Express.js APIs"), topics.get("SQL & NoSQL DBs")));
    }

    private void seedDevOpsEngineer() {
        CareerTrack track = createTrack("DevOps Engineer", "Automate infrastructure, CI/CD pipelines, container orchestration, monitoring, and cloud deployments.", "🚀", 10, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Linux Administration", createTopic(f, "Linux Administration", "Shell, filesystem structure, permissions, package management.", 20, Difficulty.BEGINNER, 1));
        topics.put("Bash Scripting", createTopic(f, "Bash Scripting", "Writing shell scripts to automate repetitive system tasks.", 15, Difficulty.BEGINNER, 2));
        topics.put("Networking Basics", createTopic(f, "Networking Basics", "Subnets, DNS, IP addresses, firewalls, and routing.", 20, Difficulty.BEGINNER, 3));
        topics.put("Git & Collaboration", createTopic(f, "Git & Collaboration", "Advanced git workflows, rebase, cherry-pick, hooks.", 10, Difficulty.BEGINNER, 4));
        topics.put("YAML & JSON basics", createTopic(f, "YAML & JSON basics", "Learning standard config structures used by tools like docker and k8s.", 8, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Docker & Containers", createTopic(c, "Docker & Containers", "Creating, managing images, containers, and Docker Compose.", 25, Difficulty.INTERMEDIATE, 1));
        topics.put("CI/CD Pipelines", createTopic(c, "CI/CD Pipelines", "Automating testing and release with GitHub Actions or Jenkins.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Infrastructure as Code", createTopic(c, "Infrastructure as Code", "Provisioning cloud resources using Terraform.", 30, Difficulty.INTERMEDIATE, 3));
        topics.put("Cloud Platforms (AWS)", createTopic(c, "Cloud Platforms (AWS)", "AWS EC2, S3, IAM, VPC, and serverless compute.", 30, Difficulty.INTERMEDIATE, 4));
        topics.put("Docker Compose Multi-container", createTopic(c, "Docker Compose Multi-container", "Linking database, backend, and cache containers in single environment.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Kubernetes", createTopic(a, "Kubernetes", "Architecture, pods, services, deployments, and helm charts.", 40, Difficulty.ADVANCED, 1));
        topics.put("Monitoring & Alerts", createTopic(a, "Monitoring & Alerts", "Setting up Prometheus, Grafana, and ELK stack.", 25, Difficulty.ADVANCED, 2));
        topics.put("Ansible Config", createTopic(a, "Ansible Config", "Automating software installations and configuration management.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("DevSecOps", createTopic(a, "DevSecOps", "Integrating security checks, container scans, SAST/DAST in pipelines.", 20, Difficulty.ADVANCED, 4));
        topics.put("Helm Package Manager", createTopic(a, "Helm Package Manager", "Creating charts, managing values files, deploying to clusters.", 20, Difficulty.ADVANCED, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Pipeline Automation", createTopic(p, "Pipeline Automation", "Creating multi-stage automated build-test-deploy pipelines.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Kubernetes Cluster Setup", createTopic(p, "Kubernetes Cluster Setup", "Setting up clusters locally and in cloud.", 20, Difficulty.ADVANCED, 2));
        topics.put("Terraform Infrastructure", createTopic(p, "Terraform Infrastructure", "Writing reusable modules for multi-tier applications.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Log Aggregation", createTopic(p, "Log Aggregation", "Deploying unified logging solutions for clusters.", 15, Difficulty.ADVANCED, 4));
        topics.put("Scripting backups", createTopic(p, "Scripting backups", "Automating db dump script uploads to cloud object storage.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Linux Diagnostics", createTopic(ip, "Linux Diagnostics", "Troubleshooting CPU, memory, disk space, and network bottlenecks.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Docker & K8s Architecture Qs", createTopic(ip, "Docker & K8s Architecture Qs", "Explaining container isolation, scheduler, and networking.", 20, Difficulty.ADVANCED, 2));
        topics.put("DevOps Scenario Questions", createTopic(ip, "DevOps Scenario Questions", "Handling production downtime, scaling alerts, and rolling back.", 25, Difficulty.ADVANCED, 3));
        topics.put("IaC Principles Qs", createTopic(ip, "IaC Principles Qs", "State files, drift detection, lock mechanisms.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Network troubleshooting", createTopic(ip, "Network troubleshooting", "Answering DNS delays, packet drops, port isolation questions.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("DevOps Certifications", createTopic(jr, "DevOps Certifications", "CKA, AWS Architect, or Terraform Associate preparation.", 20, Difficulty.ADVANCED, 1));
        topics.put("DevOps Portfolio", createTopic(jr, "DevOps Portfolio", "Documenting IaC repos, scripts, and architectures.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("DevOps Resume Review", createTopic(jr, "DevOps Resume Review", "Highlighting automation, cloud, and container experience.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Infrastructure Reviews", createTopic(jr, "Mock Infrastructure Reviews", "Explaining complex infrastructure topologies.", 15, Difficulty.ADVANCED, 4));
        topics.put("DevOps Interview Scenarios", createTopic(jr, "DevOps Interview Scenarios", "Answering deployment failures and security audit cases.", 15, Difficulty.ADVANCED, 5));

        createResource(topics.get("Linux Administration"), "Learn Linux TV Tutorials", RoadmapResourceType.VIDEO, "https://www.youtube.com/user/LearnLinuxTV", "8 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Kubernetes"), "Kubernetes for Beginners", RoadmapResourceType.COURSE, "https://www.udemy.com/course/learn-kubernetes/", "10 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "Bash Scripting", "Linux Administration");
        addDependency(topics, "Docker & Containers", "Linux Administration");
        addDependency(topics, "CI/CD Pipelines", "Docker & Containers");

        createProject(track, "Multi-stage CI/CD Pipeline", "An automated pipeline deploying a Node.js API with container scanning and Slack notifications.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/devops-pipeline", Arrays.asList(topics.get("CI/CD Pipelines"), topics.get("Docker & Containers")));
        createProject(track, "Terraform AWS Cluster", "A Terraform codebase provisioning a secure VPC, RDS database, Auto Scaling EC2 instances, and ALB.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/aws-terraform", Arrays.asList(topics.get("Infrastructure as Code"), topics.get("Cloud Platforms (AWS)")));
        createProject(track, "Kubernetes Production Setup", "A production-grade Helm configuration launching microservices on a Kubernetes cluster with Prometheus/Grafana.", Difficulty.ADVANCED, "4 weeks", "https://github.com/example/k8s-prod", Arrays.asList(topics.get("Kubernetes"), topics.get("Monitoring & Alerts")));
    }

    private void seedDataScientist() {
        CareerTrack track = createTrack("Data Scientist", "Analyze large datasets, perform statistical modeling, build predictive systems, and create data visualizations.", "📊", 12, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Python for Data Science", createTopic(f, "Python for Data Science", "Variables, control flow, functions, lists, dictionaries.", 15, Difficulty.BEGINNER, 1));
        topics.put("Linear Algebra & Calculus", createTopic(f, "Linear Algebra & Calculus", "Matrices, vectors, eigenvalues, derivatives, integrals.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Statistics & Probability", createTopic(f, "Statistics & Probability", "Distributions, hypothesis testing, Bayes theorem, regressions.", 30, Difficulty.INTERMEDIATE, 3));
        topics.put("Data Git Basics", createTopic(f, "Data Git Basics", "Version controlling data projects and notebooks.", 10, Difficulty.BEGINNER, 4));
        topics.put("Jupyter Notebooks", createTopic(f, "Jupyter Notebooks", "Configuring virtual environments, Jupyter extensions, and sharing notebooks.", 5, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Pandas & NumPy", createTopic(c, "Pandas & NumPy", "Dataframes, arrays, data manipulation, cleaning, and preprocessing.", 25, Difficulty.INTERMEDIATE, 1));
        topics.put("SQL for Data Science", createTopic(c, "SQL for Data Science", "Aggregations, window functions, and joining tables for data pull.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Data Visualization", createTopic(c, "Data Visualization", "Plotting data with Matplotlib, Seaborn, and Tableau.", 15, Difficulty.BEGINNER, 3));
        topics.put("Exploratory Data Analysis", createTopic(c, "Exploratory Data Analysis", "Identifying patterns, trends, correlations, and outliers.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Data Cleaning Techniques", createTopic(c, "Data Cleaning Techniques", "Imputing missing numbers, handling categorical strings, outlier filtering.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Machine Learning Core", createTopic(a, "Machine Learning Core", "Supervised/unsupervised models using Scikit-Learn.", 35, Difficulty.ADVANCED, 1));
        topics.put("Feature Engineering", createTopic(a, "Feature Engineering", "Scaling, encoding, selection, dimension reduction (PCA).", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Big Data Tools", createTopic(a, "Big Data Tools", "Introduction to Apache Spark and Hadoop ecosystem.", 25, Difficulty.ADVANCED, 3));
        topics.put("Model Deployment DS", createTopic(a, "Model Deployment DS", "Deploying models as microservice endpoints using FastAPI.", 20, Difficulty.ADVANCED, 4));
        topics.put("Scikit-Learn Pipelines", createTopic(a, "Scikit-Learn Pipelines", "Wrapping transformations and estimations in single pipeline objects.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Data Cleaning Pipeline", createTopic(p, "Data Cleaning Pipeline", "Automating raw data pipelines from DBs to CSVs.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("ML Pipeline setup", createTopic(p, "ML Pipeline setup", "Building training, validation, and serialization pipelines.", 20, Difficulty.ADVANCED, 2));
        topics.put("Telemetry Dashboards", createTopic(p, "Telemetry Dashboards", "Creating interactive dashboards with Streamlit.", 15, Difficulty.INTERMEDIATE, 3));
        topics.put("Spark Distributed Job", createTopic(p, "Spark Distributed Job", "Processing gigabytes of log files asynchronously.", 20, Difficulty.ADVANCED, 4));
        topics.put("Streamlit Dashboard Dev", createTopic(p, "Streamlit Dashboard Dev", "Hosting dashboards online on Streamlit Sharing.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("ML Theory Quizzes", createTopic(ip, "ML Theory Quizzes", "Bias-variance tradeoff, evaluation metrics, overfitting.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Stats & Coding Interview", createTopic(ip, "Stats & Coding Interview", "Standard coding challenges and statistics puzzles.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("A/B Testing Scenarios", createTopic(ip, "A/B Testing Scenarios", "Design, significance tests, sample size determination.", 20, Difficulty.ADVANCED, 3));
        topics.put("SQL Joins & Groups", createTopic(ip, "SQL Joins & Groups", "Writing complex queries under interview conditions.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Probability Riddles", createTopic(ip, "Probability Riddles", "Answering dynamic coins-flipping, bayesian riddle scenarios.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Kaggle Profile building", createTopic(jr, "Kaggle Profile building", "Competing and showcasing notebook solutions.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Resume & Cover Letter", createTopic(jr, "Resume & Cover Letter", "Quantifying impact, highlighting predictive project results.", 10, Difficulty.BEGINNER, 2));
        topics.put("Job Applications Strategy", createTopic(jr, "Job Applications Strategy", "Applying for roles, technical portfolios preparation.", 10, Difficulty.BEGINNER, 3));
        topics.put("Data Science Mock Interviews", createTopic(jr, "Data Science Mock Interviews", "Responding to case studies and model design scenarios.", 15, Difficulty.ADVANCED, 4));
        topics.put("DS Portfolio Presentation", createTopic(jr, "DS Portfolio Presentation", "Preparing slide decks reviewing model precision tradeoffs.", 10, Difficulty.INTERMEDIATE, 5));

        createResource(topics.get("Python for Data Science"), "Python for Data Science Full Course", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=edvg4eHi_Mw", "5 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Machine Learning Core"), "Machine Learning A-Z", RoadmapResourceType.COURSE, "https://www.udemy.com/course/machinelearning/", "44 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "Pandas & NumPy", "Python for Data Science");
        addDependency(topics, "Exploratory Data Analysis", "Pandas & NumPy");
        addDependency(topics, "Exploratory Data Analysis", "Statistics & Probability");

        createProject(track, "House Price Predictor", "A machine learning pipeline using linear regression and random forests, deployed on FastAPI.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/house-prediction", Arrays.asList(topics.get("Machine Learning Core"), topics.get("Model Deployment DS")));
        createProject(track, "Customer Segmentation Engine", "K-Means clustering project analyzing marketing database records with Streamlit visualization.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/customer-segmentation", Arrays.asList(topics.get("Pandas & NumPy"), topics.get("Exploratory Data Analysis")));
        createProject(track, "Credit Card Fraud Detector", "An extreme gradient boosting model (XGBoost) resolving highly imbalanced dataset distributions.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/fraud-detection", Arrays.asList(topics.get("Machine Learning Core"), topics.get("Feature Engineering")));
    }

    private void seedAiMlEngineer() {
        CareerTrack track = createTrack("AI/ML Engineer", "Build advanced deep learning models, natural language processors, and computer vision systems.", "🧠", 12, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Python Programming ML", createTopic(f, "Python Programming ML", "Advanced Python syntax, generators, decorators, matrix math.", 20, Difficulty.BEGINNER, 1));
        topics.put("Math for AI", createTopic(f, "Math for AI", "Vector calculus, optimization, gradients, matrix decomposition.", 30, Difficulty.ADVANCED, 2));
        topics.put("Probability & Statistics AI", createTopic(f, "Probability & Statistics AI", "Bayesian inference, estimation, distributions, entropy.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("Git for AI", createTopic(f, "Git for AI", "Git basics and tracking model configurations.", 10, Difficulty.BEGINNER, 4));
        topics.put("Numpy & Vectorization", createTopic(f, "Numpy & Vectorization", "Vectorized calculations, array operations, broadcasting structures.", 15, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Machine Learning Basics", createTopic(c, "Machine Learning Basics", "Supervised, unsupervised models, regression, decision trees.", 30, Difficulty.INTERMEDIATE, 1));
        topics.put("Deep Learning Foundations", createTopic(c, "Deep Learning Foundations", "Perceptrons, backpropagation, activation functions, optimizers.", 35, Difficulty.INTERMEDIATE, 2));
        topics.put("PyTorch Ecosystem", createTopic(c, "PyTorch Ecosystem", "Tensors, autograd, model definitions, and custom training loops.", 30, Difficulty.INTERMEDIATE, 3));
        topics.put("Neural Networks Architecture", createTopic(c, "Neural Networks Architecture", "Feedforward, convolutional networks (CNNs), and recurrent networks (RNNs).", 25, Difficulty.INTERMEDIATE, 4));
        topics.put("Dataset Custom Loaders", createTopic(c, "Dataset Custom Loaders", "Writing custom PyTorch Dataset and DataLoader objects.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Natural Language Processing", createTopic(a, "Natural Language Processing", "Transformers, attention mechanisms, BERT, GPT models.", 35, Difficulty.ADVANCED, 1));
        topics.put("Computer Vision Basics", createTopic(a, "Computer Vision Basics", "Image classification, object detection (YOLO), segmentation.", 30, Difficulty.ADVANCED, 2));
        topics.put("LLM Engineering", createTopic(a, "LLM Engineering", "Fine-tuning models, LangChain, vector databases (Pinecone), RAG.", 35, Difficulty.ADVANCED, 3));
        topics.put("Model Deployment & Optimization", createTopic(a, "Model Deployment & Optimization", "Quantization, ONNX, serving models via Triton Server.", 20, Difficulty.ADVANCED, 4));
        topics.put("TensorBoard Logging", createTopic(a, "TensorBoard Logging", "Logging loss, gradients distributions, and precision curves dynamically.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Deep Learning Pipeline", createTopic(p, "Deep Learning Pipeline", "Training pipelines utilizing Weights & Biases telemetry.", 20, Difficulty.ADVANCED, 1));
        topics.put("RAG Application", createTopic(p, "RAG Application", "Ingesting documents into vector db and querying via LLM.", 20, Difficulty.ADVANCED, 2));
        topics.put("CV Inference System", createTopic(p, "CV Inference System", "Deploying object detection endpoint optimized for CPU.", 15, Difficulty.ADVANCED, 3));
        topics.put("Model Distillation", createTopic(p, "Model Distillation", "Distilling large model knowledge into lightweight targets.", 20, Difficulty.ADVANCED, 4));
        topics.put("MLflow Run Tracking", createTopic(p, "MLflow Run Tracking", "Tracking parameters, artifact files, and metrics across experiments.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Deep Learning Math Qs", createTopic(ip, "Deep Learning Math Qs", "Calculating gradients, backpropagation steps, convolutions dimensions.", 25, Difficulty.ADVANCED, 1));
        topics.put("NLP & CV Concepts Qs", createTopic(ip, "NLP & CV Concepts Qs", "Self-attention mechanics, anchor boxes, IoU calculations.", 20, Difficulty.ADVANCED, 2));
        topics.put("ML Coding Challenges", createTopic(ip, "ML Coding Challenges", "Implementing K-Means, logistic regression, or custom layers in Numpy.", 25, Difficulty.ADVANCED, 3));
        topics.put("System Design for ML", createTopic(ip, "System Design for ML", "Designing recommendation systems or search ranking backend.", 30, Difficulty.ADVANCED, 4));
        topics.put("Backprop Derivations", createTopic(ip, "Backprop Derivations", "Deriving chain rule matrix shapes for MLP backprop layers.", 25, Difficulty.ADVANCED, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("AI Portfolio on GitHub", createTopic(jr, "AI Portfolio on GitHub", "Documenting custom architectures, models, and Jupyter notebooks.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Resume for AI Engineer", createTopic(jr, "Resume for AI Engineer", "Emphasizing framework experience, custom training pipelines.", 10, Difficulty.BEGINNER, 2));
        topics.put("AI Networking & LinkedIn", createTopic(jr, "AI Networking & LinkedIn", "Connecting with AI research labs and hiring managers.", 10, Difficulty.BEGINNER, 3));
        topics.put("AI Mock Interviews", createTopic(jr, "AI Mock Interviews", "Answering deep learning case studies under pressure.", 15, Difficulty.ADVANCED, 4));
        topics.put("AI Model Hosting costs", createTopic(jr, "AI Model Hosting costs", "Estimating server costs for deploying LLM endpoints locally vs APIs.", 12, Difficulty.INTERMEDIATE, 5));

        createResource(topics.get("Math for AI"), "Mathematics for Machine Learning", RoadmapResourceType.COURSE, "https://www.coursera.org/specializations/mathematics-machine-learning", "15 hours", Difficulty.INTERMEDIATE, true, "Coursera");
        createResource(topics.get("Deep Learning Foundations"), "Deep Learning Specialization", RoadmapResourceType.COURSE, "https://www.coursera.org/specializations/deep-learning", "40 hours", Difficulty.ADVANCED, false, "Coursera");

        addDependency(topics, "Math for AI", "Python Programming ML");
        addDependency(topics, "Deep Learning Foundations", "Math for AI");
        addDependency(topics, "PyTorch Ecosystem", "Deep Learning Foundations");

        createProject(track, "RAG Knowledge Base Chatbot", "A document-based conversational chatbot utilizing OpenAI/Llama, LangChain, and Pinecone vector store.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/rag-chatbot", Arrays.asList(topics.get("LLM Engineering"), topics.get("Natural Language Processing")));
        createProject(track, "Real-time Object Detection API", "A FastAPI backend serving custom trained YOLOv8 model for image classification and object detection.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/object-detection", Arrays.asList(topics.get("Computer Vision Basics"), topics.get("Model Deployment & Optimization")));
        createProject(track, "Sentiment Classification Engine", "A fine-tuned DistilBERT classification pipeline using PyTorch and Hugging Face Hub.", Difficulty.ADVANCED, "2 weeks", "https://github.com/example/sentiment-engine", Arrays.asList(topics.get("PyTorch Ecosystem"), topics.get("Natural Language Processing")));
    }

    private void seedPythonWithAiMl() {
        CareerTrack track = createTrack("Python with AI/ML", "Learn Python programming alongside core artificial intelligence and machine learning technologies.", "🐍🤖", 10, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Python Core Syntax", createTopic(f, "Python Core Syntax", "Variables, conditionals, loops, lists, dictionaries.", 15, Difficulty.BEGINNER, 1));
        topics.put("Python Functions & OOP", createTopic(f, "Python Functions & OOP", "Writing functions, modules, class declarations, and objects.", 20, Difficulty.BEGINNER, 2));
        topics.put("Math Foundations ML", createTopic(f, "Math Foundations ML", "Probability, matrices, statistical metrics, gradients.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Git Basics Python", createTopic(f, "Git Basics Python", "Git commit, status, push, pull, repository setup.", 10, Difficulty.BEGINNER, 4));
        topics.put("Python Package Managers", createTopic(f, "Python Package Managers", "Understanding packages installation using pip, pipenv, and conda.", 8, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Data Analysis (Pandas)", createTopic(c, "Data Analysis (Pandas)", "Reading datasets, grouping, filtering, cleaning data.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Scikit-Learn ML", createTopic(c, "Scikit-Learn ML", "Regressions, decisions trees, support vector machines, clustering.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("SQL Databases Basics", createTopic(c, "SQL Databases Basics", "Table creation, SQL select queries, and python DB interfaces.", 15, Difficulty.BEGINNER, 3));
        topics.put("Model Evaluations", createTopic(c, "Model Evaluations", "Mean squared error, classification reports, ROC curve, cross-validation.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Jupyter Data Exploration", createTopic(c, "Jupyter Data Exploration", "Writing inline plots, running statistics blocks on datasets inside Jupyter.", 10, Difficulty.BEGINNER, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Neural Networks (Keras)", createTopic(a, "Neural Networks (Keras)", "Constructing feedforward neural networks using Keras/TensorFlow.", 30, Difficulty.ADVANCED, 1));
        topics.put("Unsupervised Learning", createTopic(a, "Unsupervised Learning", "PCA, K-Means clustering, anomaly detection.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Prompt Engineering", createTopic(a, "Prompt Engineering", "System prompts, dynamic inputs, optimizing LLM outputs.", 15, Difficulty.BEGINNER, 3));
        topics.put("API & OpenAI Integration", createTopic(a, "API & OpenAI Integration", "Interfacing with OpenAI GPT models using python-openai.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("LangChain Chains", createTopic(a, "LangChain Chains", "Chaining prompts, memory states, parsing outputs using LangChain templates.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Movie Recommender", createTopic(p, "Movie Recommender", "System predicting movie rankings based on user preferences.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Sentiment Analysis Engine", createTopic(p, "Sentiment Analysis Engine", "Parsing text streams and classifying positive/negative tones.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Automated Reporting tool", createTopic(p, "Automated Reporting tool", "Extracting data from DB, running analysis, generating PDFs.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Simple GPT Assistant", createTopic(p, "Simple GPT Assistant", "Terminal application managing conversation memory.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Gradio User Interfaces", createTopic(p, "Gradio User Interfaces", "Building instant web layouts for hosting machine learning models.", 15, Difficulty.BEGINNER, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Python Logic & Algorithms", createTopic(ip, "Python Logic & Algorithms", "Standard python logical questions, dictionaries, string manipulations.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("ML Framework Questions", createTopic(ip, "ML Framework Questions", "Comparing algorithms, scaling data, optimizing metrics.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Basic System Design ML", createTopic(ip, "Basic System Design ML", "Structuring data pipelines, scheduling batch training.", 25, Difficulty.ADVANCED, 3));
        topics.put("SQL Queries Prep", createTopic(ip, "SQL Queries Prep", "Answering standard database queries under time constraints.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("ML Metric tradeoffs", createTopic(ip, "ML Metric tradeoffs", "Explaining precision-recall curve choices, F1 vs accuracy.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Python Portfolio Site", createTopic(jr, "Python Portfolio Site", "Building simple Streamlit portfolios, hosting on Streamlit Cloud.", 15, Difficulty.BEGINNER, 1));
        topics.put("Technical Resume review", createTopic(jr, "Technical Resume review", "Highlighting python coding and machine learning implementations.", 10, Difficulty.BEGINNER, 2));
        topics.put("LinkedIn & Job Search", createTopic(jr, "LinkedIn & Job Search", "Engaging in communities, identifying entry-level ML analyst roles.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Tech Interviews Python", createTopic(jr, "Mock Tech Interviews Python", "Simulating junior ML engineer interviews.", 15, Difficulty.ADVANCED, 4));
        topics.put("AI Ethics & BI Policies", createTopic(jr, "AI Ethics & BI Policies", "Understanding privacy data laws, compliance when running AI operations.", 8, Difficulty.BEGINNER, 5));

        createResource(topics.get("Python Core Syntax"), "Python for Everybody Specialization", RoadmapResourceType.COURSE, "https://www.coursera.org/specializations/python", "20 hours", Difficulty.BEGINNER, true, "Coursera");
        createResource(topics.get("Scikit-Learn ML"), "Machine Learning with Python", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=eqvg4eHi_Mw", "8 hours", Difficulty.INTERMEDIATE, true, "YouTube");

        addDependency(topics, "Python Functions & OOP", "Python Core Syntax");
        addDependency(topics, "Data Analysis (Pandas)", "Python Functions & OOP");
        addDependency(topics, "Scikit-Learn ML", "Data Analysis (Pandas)");

        createProject(track, "Movie Recommendation Dashboard", "A recommendation system predicting movie rankings using collaborative filtering in Streamlit.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/movie-recommender", Arrays.asList(topics.get("Scikit-Learn ML"), topics.get("Data Analysis (Pandas)")));
        createProject(track, "Text Sentiment Classifier", "A classification model grading movie/product reviews into positive or negative sentiments.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/sentiment-classifier", Arrays.asList(topics.get("Scikit-Learn ML"), topics.get("Data Analysis (Pandas)")));
        createProject(track, "AI Agent Document Assistant", "A document QA system parsing PDF files, index into database and querying OpenAI.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/doc-assistant", Arrays.asList(topics.get("API & OpenAI Integration"), topics.get("Prompt Engineering")));
    }

    private void seedAndroidDeveloper() {
        CareerTrack track = createTrack("Android Developer", "Build native mobile applications using Kotlin, Android SDK, Jetpack Compose, and modern architecture.", "🤖", 8, DemandLevel.MEDIUM);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Kotlin Programming", createTopic(f, "Kotlin Programming", "Kotlin syntax, variables, data classes, null safety, lambdas.", 20, Difficulty.BEGINNER, 1));
        topics.put("Android Studio Basics", createTopic(f, "Android Studio Basics", "IDE environment, project structure, Emulator setup.", 10, Difficulty.BEGINNER, 2));
        topics.put("Android Layouts & XML", createTopic(f, "Android Layouts & XML", "Traditional views, constraint layout, styles.", 15, Difficulty.BEGINNER, 3));
        topics.put("Mobile Version Control", createTopic(f, "Mobile Version Control", "Git basics and configuration of gitignore for Android.", 10, Difficulty.BEGINNER, 4));
        topics.put("Java to Kotlin transition", createTopic(f, "Java to Kotlin transition", "Comparing loops, static methods, class initialization differences.", 12, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Jetpack Compose", createTopic(c, "Jetpack Compose", "Declarative UI programming, state management, recomposition.", 35, Difficulty.INTERMEDIATE, 1));
        topics.put("ViewModel & LiveData", createTopic(c, "ViewModel & LiveData", "Lifecycle-aware components, MVVM pattern, lifecycle scopes.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Kotlin Coroutines", createTopic(c, "Kotlin Coroutines", "Asynchronous programming, dispatchers, structured concurrency.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("Android SDK Core", createTopic(c, "Android SDK Core", "Activities, Fragments, Intents, permissions model.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Android Navigation Architecture", createTopic(c, "Android Navigation Architecture", "Passing arguments, setting up navigation graphs, conditional routes.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Room Database", createTopic(a, "Room Database", "SQLite abstraction, entities, DAOs, relationships.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Retrofit Networking", createTopic(a, "Retrofit Networking", "Consuming HTTP REST APIs, serialization, error handling.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Dependency Injection (Hilt)", createTopic(a, "Dependency Injection (Hilt)", "DI concepts, Hilt modules, inject views/viewmodels.", 25, Difficulty.ADVANCED, 3));
        topics.put("WorkManager", createTopic(a, "WorkManager", "Background tasks, constraints, periodic syncs.", 20, Difficulty.ADVANCED, 4));
        topics.put("Coroutines Exception Handling", createTopic(a, "Coroutines Exception Handling", "SupervisorJobs, handling network failures inside child coroutines scopes.", 15, Difficulty.ADVANCED, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("App Flow & Navigation", createTopic(p, "App Flow & Navigation", "Navigation Compose, deep linking, passing arguments.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Clean Architecture mobile", createTopic(p, "Clean Architecture mobile", "Layering android code into data, domain, UI blocks.", 25, Difficulty.ADVANCED, 2));
        topics.put("Testing Android Apps", createTopic(p, "Testing Android Apps", "Unit tests for viewmodels, instrumentation tests with Espresso.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Android Profiling", createTopic(p, "Android Profiling", "Memory leaks, CPU profiling, frame rendering analysis.", 15, Difficulty.ADVANCED, 4));
        topics.put("API Key Security mobile", createTopic(p, "API Key Security mobile", "Storing keys securely inside Gradle properties, hiding key assets.", 10, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Android Lifecycles Qs", createTopic(ip, "Android Lifecycles Qs", "Activity/Fragment lifecycle states, process death.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Kotlin Coroutines Qs", createTopic(ip, "Kotlin Coroutines Qs", "Flow, SharedFlow, StateFlow, channel vs flow, scopes.", 20, Difficulty.ADVANCED, 2));
        topics.put("Android Jetpack Qs", createTopic(ip, "Android Jetpack Qs", "ViewModel persistence, Navigation controller, compose internals.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("System Design Mobile", createTopic(ip, "System Design Mobile", "Designing offline-first apps, image loading libraries caching.", 30, Difficulty.ADVANCED, 4));
        topics.put("Memory leak analysis", createTopic(ip, "Memory leak analysis", "Answering questions on static contexts, leak detection using LeakCanary.", 20, Difficulty.ADVANCED, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Play Store Publishing", createTopic(jr, "Play Store Publishing", "App bundling (AAB), signing keys, store listing optimization.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Android Developer Portfolio", createTopic(jr, "Android Developer Portfolio", "Showcasing apps on GitHub with architecture diagrams.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Technical Resume Android", createTopic(jr, "Technical Resume Android", "Emphasizing SDK, Kotlin, Compose, and architecture skills.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Mobile Interviews", createTopic(jr, "Mock Mobile Interviews", "Participating in native android mock interviews.", 15, Difficulty.ADVANCED, 4));
        topics.put("App Store guidelines", createTopic(jr, "App Store guidelines", "Understanding privacy policies, content ratings, and platform deployment compliance.", 10, Difficulty.BEGINNER, 5));

        createResource(topics.get("Kotlin Programming"), "Kotlin Boot Camp for Programmers", RoadmapResourceType.COURSE, "https://www.udacity.com/course/kotlin-bootcamp-for-programmers--ud9011", "10 hours", Difficulty.BEGINNER, true, "Udacity");
        createResource(topics.get("Jetpack Compose"), "Jetpack Compose Tutorial", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=amq97711uN0", "4 hours", Difficulty.INTERMEDIATE, true, "YouTube");

        addDependency(topics, "Android SDK Core", "Kotlin Programming");
        addDependency(topics, "Jetpack Compose", "Android SDK Core");
        addDependency(topics, "ViewModel & LiveData", "Jetpack Compose");

        createProject(track, "Offline Expense Tracker", "An offline-first expense manager app utilizing Room database and Jetpack Compose.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/android-expenses", Arrays.asList(topics.get("Room Database"), topics.get("Jetpack Compose")));
        createProject(track, "Weather Forecast App", "A weather forecast app utilizing Retrofit to consume openweather APIs with Coroutines and flows.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/android-weather", Arrays.asList(topics.get("Retrofit Networking"), topics.get("Kotlin Coroutines"), topics.get("Jetpack Compose")));
        createProject(track, "Real-time Mobile Chat", "A mobile chat application utilizing Firebase Firestore real-time updates and Hilt dependency injection.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/android-chat", Arrays.asList(topics.get("Dependency Injection (Hilt)"), topics.get("Jetpack Compose")));
    }

    private void seedFlutterDeveloper() {
        CareerTrack track = createTrack("Flutter Developer", "Build cross-platform mobile, web, and desktop applications using Dart and Flutter framework.", "💙", 7, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Dart Basics", createTopic(f, "Dart Basics", "Variables, operations, data structures, control flow.", 15, Difficulty.BEGINNER, 1));
        topics.put("OOP in Dart", createTopic(f, "OOP in Dart", "Classes, inheritance, interfaces, mixins, extension methods.", 20, Difficulty.BEGINNER, 2));
        topics.put("Flutter SDK Intro", createTopic(f, "Flutter SDK Intro", "Flutter setup, folder structure, hot reload.", 10, Difficulty.BEGINNER, 3));
        topics.put("Flutter Version Control", createTopic(f, "Flutter Version Control", "Git setup and repository commits.", 10, Difficulty.BEGINNER, 4));
        topics.put("Dart Package Management", createTopic(f, "Dart Package Management", "Using pubspec.yaml file, dependency constraints, pub get protocols.", 8, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Flutter UI & Widgets", createTopic(c, "Flutter UI & Widgets", "Stateless vs Stateful widgets, material components, layouts.", 30, Difficulty.INTERMEDIATE, 1));
        topics.put("State Management (Provider)", createTopic(c, "State Management (Provider)", "Provider, ChangeNotifier, consumer pattern.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Local Storage Flutter", createTopic(c, "Local Storage Flutter", "SQLite database and Hive storage integrations.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("API & HTTP integration", createTopic(c, "API & HTTP integration", "Using Http/Dio package, parsing JSON, futures.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Flutter Theme Customization", createTopic(c, "Flutter Theme Customization", "Defining light/dark themes, custom text themes, shape modifications.", 12, Difficulty.BEGINNER, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Bloc State Management", createTopic(a, "Bloc State Management", "Streams, events, states, bloc provider and builder.", 30, Difficulty.ADVANCED, 1));
        topics.put("Firebase Integration", createTopic(a, "Firebase Integration", "Firestore, auth, storage, push notifications.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Flutter Animations", createTopic(a, "Flutter Animations", "Implicit vs explicit animations, custom painters.", 20, Difficulty.ADVANCED, 3));
        topics.put("Mobile CI/CD", createTopic(a, "Mobile CI/CD", "Automated builds and deployments using Codemagic or Fastlane.", 20, Difficulty.ADVANCED, 4));
        topics.put("Flutter Web deployment", createTopic(a, "Flutter Web deployment", "Configuring index.html, routing configs, optimizations for hosting.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Navigation & Routing", createTopic(p, "Navigation & Routing", "Navigator 2.0, GoRouter, page routes.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Clean Architecture Flutter", createTopic(p, "Clean Architecture Flutter", "Separating UI, business logic, and data storage.", 25, Difficulty.ADVANCED, 2));
        topics.put("Widget & Integration Tests", createTopic(p, "Widget & Integration Tests", "Unit, widget, and integration test setup.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Flutter Performance Tuning", createTopic(p, "Flutter Performance Tuning", "Const widgets, profiling CPU/memory, image optimizations.", 15, Difficulty.ADVANCED, 4));
        topics.put("Local SQL database sync", createTopic(p, "Local SQL database sync", "Creating background synchronization channels with online APIs.", 25, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Flutter Lifecycles", createTopic(ip, "Flutter Lifecycles", "Stateful widget lifecycle, app lifecycle states.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Streams & Future Qs", createTopic(ip, "Streams & Future Qs", "Event loops in Dart, streams vs futures, async/await.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Platform Channels", createTopic(ip, "Platform Channels", "Calling native Swift/Kotlin code from Flutter.", 20, Difficulty.ADVANCED, 3));
        topics.put("State Management Compare", createTopic(ip, "State Management Compare", "Provider vs Bloc vs Riverpod comparison.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Flutter build modes", createTopic(ip, "Flutter build modes", "Explaining debug, profile, and release build compiler changes.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("App Publishing", createTopic(jr, "App Publishing", "Releasing iOS & Android versions, provisioning profiles.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Flutter Portfolio website", createTopic(jr, "Flutter Portfolio website", "Hosting portfolio and web demos on GitHub pages.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Flutter Resume crafting", createTopic(jr, "Flutter Resume crafting", "Emphasizing cross-platform achievements, state management.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Interviews Flutter", createTopic(jr, "Mock Interviews Flutter", "Simulating Flutter technical screens.", 15, Difficulty.ADVANCED, 4));
        topics.put("Publishing to TestFlight", createTopic(jr, "Publishing to TestFlight", "Beta testing setups, distributing testing builds to users.", 12, Difficulty.INTERMEDIATE, 5));

        createResource(topics.get("Dart Basics"), "Dart Tutorial", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=F3JuuQ29yD0", "3 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Flutter UI & Widgets"), "Flutter & Dart - The Complete Guide", RoadmapResourceType.COURSE, "https://www.udemy.com/course/learn-flutter-dart-to-build-ios-android-apps/", "42 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "OOP in Dart", "Dart Basics");
        addDependency(topics, "Flutter UI & Widgets", "OOP in Dart");
        addDependency(topics, "State Management (Provider)", "Flutter UI & Widgets");

        createProject(track, "Habit Tracker App", "An elegant habit tracking mobile app utilizing Hive local storage and Provider state management.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/flutter-habits", Arrays.asList(topics.get("Local Storage Flutter"), topics.get("State Management (Provider)")));
        createProject(track, "Notes App with Sync", "A notes management app with SQLite local caching and Firestore sync utilizing Bloc framework.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/flutter-notes", Arrays.asList(topics.get("Bloc State Management"), topics.get("Firebase Integration")));
        createProject(track, "E-Commerce Mobile Store", "A full-featured shopping application consuming REST APIs with product listings and payment simulation.", Difficulty.INTERMEDIATE, "3 weeks", "https://github.com/example/flutter-shop", Arrays.asList(topics.get("API & HTTP integration"), topics.get("Flutter UI & Widgets")));
    }

    private void seedCybersecurityEngineer() {
        CareerTrack track = createTrack("Cybersecurity Engineer", "Secure networks, applications, and operating systems against malware, hacking, and unauthorized access.", "🛡️", 10, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Computer Networks TCP", createTopic(f, "Computer Networks TCP", "OSI model, TCP/IP, DNS, subnets, routers, Wireshark.", 25, Difficulty.BEGINNER, 1));
        topics.put("Operating System Admin", createTopic(f, "Operating System Admin", "Linux CLI administration, Windows registry, processes.", 20, Difficulty.BEGINNER, 2));
        topics.put("Python for Hacking", createTopic(f, "Python for Hacking", "Python scripting for automation, requests, sockets.", 20, Difficulty.BEGINNER, 3));
        topics.put("Security Git basics", createTopic(f, "Security Git basics", "Basic version control for scripts and configuration files.", 10, Difficulty.BEGINNER, 4));
        topics.put("Virtualbox & VMs setup", createTopic(f, "Virtualbox & VMs setup", "Configuring hypervisors and setting up isolated target environments.", 10, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Basic Cryptography", createTopic(c, "Basic Cryptography", "Symmetric/Asymmetric encryption, hashing algorithms, salts.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Identity & Access", createTopic(c, "Identity & Access", "IAM systems, MFA, Active Directory setup, LDAP.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("SIEM Systems", createTopic(c, "SIEM Systems", "Security logs analysis, Splunk integration, alert rules.", 25, Difficulty.INTERMEDIATE, 3));
        topics.put("Firewalls & IDS", createTopic(c, "Firewalls & IDS", "Configuring pfSense, Snort rules, network isolation.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Linux PAM & Auth controls", createTopic(c, "Linux PAM & Auth controls", "Hardening authentication modules, password strength configs.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Penetration Testing", createTopic(a, "Penetration Testing", "Nmap, Metasploit, privilege escalation, Kali tools.", 35, Difficulty.ADVANCED, 1));
        topics.put("Web App Security", createTopic(a, "Web App Security", "OWASP Top 10 vulnerabilities (SQLi, XSS, CSRF).", 30, Difficulty.ADVANCED, 2));
        topics.put("Cloud Security", createTopic(a, "Cloud Security", "Securing AWS S3, IAM, CloudTrail auditing.", 25, Difficulty.ADVANCED, 3));
        topics.put("Incident Response", createTopic(a, "Incident Response", "Malware analysis, forensic investigations, system recovery.", 25, Difficulty.ADVANCED, 4));
        topics.put("Buffer Overflow basics", createTopic(a, "Buffer Overflow basics", "Understanding call stack execution, registers configurations, writing basic shells.", 25, Difficulty.ADVANCED, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Vulnerability Scanning Dev", createTopic(p, "Vulnerability Scanning Dev", "Writing python network scanning utilities.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Securing Web Forms", createTopic(p, "Securing Web Forms", "Patching vulnerabilities on vulnerable server setups.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Splunk Monitoring setup", createTopic(p, "Splunk Monitoring setup", "Ingesting system logs and writing alert alerts.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Penetration Testing report", createTopic(p, "Penetration Testing report", "Documenting step-by-step target breaches.", 15, Difficulty.ADVANCED, 4));
        topics.put("Security Policy creation", createTopic(p, "Security Policy creation", "Drafting corporate password rules, access templates.", 15, Difficulty.BEGINNER, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Security Protocols Qs", createTopic(ip, "Security Protocols Qs", "Explaining SSL/TLS handshakes, SSH keys, IPsec.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Incident Handling Qs", createTopic(ip, "Incident Handling Qs", "Walking through ransomware or network breach containment.", 20, Difficulty.ADVANCED, 2));
        topics.put("Ethical Hacking Qs", createTopic(ip, "Ethical Hacking Qs", "Explaining buffer overflows, SQL injection mechanisms.", 20, Difficulty.ADVANCED, 3));
        topics.put("Linux Hardening Qs", createTopic(ip, "Linux Hardening Qs", "Securing sshd configurations, sudoers settings, firewall rules.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("OWASP vuln explanations", createTopic(ip, "OWASP vuln explanations", "Explaining security mitigations for SSRF, broken auth controls.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Security Certifications Prep", createTopic(jr, "Security Certifications Prep", "Preparing CompTIA Security+, CEH, or eJPT exams.", 20, Difficulty.ADVANCED, 1));
        topics.put("GitHub Security scripts", createTopic(jr, "GitHub Security scripts", "Polishing script libraries, defensive setups on GitHub.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Cybersecurity Resume Review", createTopic(jr, "Cybersecurity Resume Review", "Emphasizing lab experiences, network knowledge, script building.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Incident Scenarios", createTopic(jr, "Mock Incident Scenarios", "Answering defensive security scenarios.", 15, Difficulty.ADVANCED, 4));
        topics.put("CTF Competitions play", createTopic(jr, "CTF Competitions play", "Participating in online capture-the-flag competitions, documenting walkthroughs.", 20, Difficulty.INTERMEDIATE, 5));

        createResource(topics.get("Computer Networks TCP"), "CompTIA Network+ Course", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=qpO5U1H7L_c", "12 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Penetration Testing"), "Practical Ethical Hacking", RoadmapResourceType.COURSE, "https://academy.tcm-sec.com/p/practical-ethical-hacking-the-complete-course", "25 hours", Difficulty.ADVANCED, false, "TCM Academy");

        addDependency(topics, "Operating System Admin", "Computer Networks TCP");
        addDependency(topics, "Python for Hacking", "Operating System Admin");
        addDependency(topics, "Basic Cryptography", "Computer Networks TCP");

        createProject(track, "Python Vulnerability Scanner", "A python-based port scanner and service banners grabber with vulnerability reports.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/py-scanner", Arrays.asList(topics.get("Python for Hacking"), topics.get("Computer Networks TCP")));
        createProject(track, "Secure Node.js Login API", "An API backend protected against SQL injection, XSS, brute force attacks, utilizing Bcrypt and JWT.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/secure-auth", Arrays.asList(topics.get("Web App Security"), topics.get("Basic Cryptography")));
        createProject(track, "Splunk Log Analyzer Lab", "A local virtual network feeding auth logs into Splunk server with real-time brute force alerts.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/splunk-lab", Arrays.asList(topics.get("SIEM Systems"), topics.get("Operating System Admin")));
    }

    private void seedBlockchainDeveloper() {
        CareerTrack track = createTrack("Blockchain Developer", "Develop smart contracts, decentralized applications (dApps), and explore cryptographic consensus models.", "🔗", 10, DemandLevel.MEDIUM);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Cryptography Basics", createTopic(f, "Cryptography Basics", "Hashes, public/private keys, digital signatures, Merkle trees.", 20, Difficulty.BEGINNER, 1));
        topics.put("Distributed Systems", createTopic(f, "Distributed Systems", "P2P networks, consensus mechanisms, fault tolerance.", 20, Difficulty.BEGINNER, 2));
        topics.put("Web Development Basics", createTopic(f, "Web Development Basics", "HTML, CSS, JavaScript, and HTTP endpoints.", 15, Difficulty.BEGINNER, 3));
        topics.put("Blockchain Git Basics", createTopic(f, "Blockchain Git Basics", "Basic git workflow for smart contract code.", 10, Difficulty.BEGINNER, 4));
        topics.put("Remix Online IDE", createTopic(f, "Remix Online IDE", "Writing, compiling, and deploying basic solidity scripts on browser virtual networks.", 10, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Blockchain Architecture", createTopic(c, "Blockchain Architecture", "Transactions, blocks, memory pools, EVM.", 25, Difficulty.INTERMEDIATE, 1));
        topics.put("Solidity Programming", createTopic(c, "Solidity Programming", "Solidity syntax, types, mappings, events, inheritance.", 35, Difficulty.INTERMEDIATE, 2));
        topics.put("Hardhat Development Suite", createTopic(c, "Hardhat Development Suite", "Compiling, deploying, testing contracts using Hardhat.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Smart Contract Security", createTopic(c, "Smart Contract Security", "Reentrancy, integer overflow, flash loans, audits.", 25, Difficulty.INTERMEDIATE, 4));
        topics.put("Solidity Events & Logging", createTopic(c, "Solidity Events & Logging", "Emitting events, index topics configurations, filtering logs.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Ethers.js Integration", createTopic(a, "Ethers.js Integration", "Interacting with smart contracts from frontend Javascript.", 25, Difficulty.INTERMEDIATE, 1));
        topics.put("dApp Frontend Dev", createTopic(a, "dApp Frontend Dev", "Building React frontends connecting to MetaMask wallets.", 30, Difficulty.INTERMEDIATE, 2));
        topics.put("DeFi & Tokens", createTopic(a, "DeFi & Tokens", "ERC-20, ERC-721 token standards, AMMs, liquidity pools.", 30, Difficulty.ADVANCED, 3));
        topics.put("Layer 2 & Scaling", createTopic(a, "Layer 2 & Scaling", "Optimistic rollups, ZK-Rollups, sidechains.", 20, Difficulty.ADVANCED, 4));
        topics.put("IPFS File Storage dApps", createTopic(a, "IPFS File Storage dApps", "Hosting decentralized media files using IPFS nodes.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Token Development", createTopic(p, "Token Development", "Creating and deploying custom utility tokens.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("dApp Connection logic", createTopic(p, "dApp Connection logic", "Connecting web client to local hardhat node.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Multi-sig Wallets", createTopic(p, "Multi-sig Wallets", "Smart contract requiring multiple confirmations for payout.", 25, Difficulty.ADVANCED, 3));
        topics.put("Contract Testing Suites", createTopic(p, "Contract Testing Suites", "Writing unit tests verifying storage updates.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Gas optimization reports", createTopic(p, "Gas optimization reports", "Comparing storage variable arrangements and code outputs.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Solidity Security Qs", createTopic(ip, "Solidity Security Qs", "Explaining reentrancy attacks, contract selfdestruct behavior.", 20, Difficulty.ADVANCED, 1));
        topics.put("Consensus Algorithms Qs", createTopic(ip, "Consensus Algorithms Qs", "PoW vs PoS vs PBFT differences.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("EVM Internals Qs", createTopic(ip, "EVM Internals Qs", "Storage vs Memory vs Calldata gas optimization.", 20, Difficulty.ADVANCED, 3));
        topics.put("Cryptography Math Qs", createTopic(ip, "Cryptography Math Qs", "ECDSA signatures, SHA256 collisions.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Reentrancy preventions", createTopic(ip, "Reentrancy preventions", "Explaining mutex locks, check-effects-interactions coding layout.", 20, Difficulty.ADVANCED, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Smart Contract Audits", createTopic(jr, "Smart Contract Audits", "Compiling security reports for open-source contracts.", 20, Difficulty.ADVANCED, 1));
        topics.put("Blockchain Portfolio", createTopic(jr, "Blockchain Portfolio", "Linking verified Etherscan contracts to GitHub.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Blockchain Resume crafting", createTopic(jr, "Blockchain Resume crafting", "Emphasizing Solidity, Hardhat, and dApp experience.", 10, Difficulty.BEGINNER, 3));
        topics.put("Blockchain Mock Interviews", createTopic(jr, "Blockchain Mock Interviews", "Responding to gas optimization and token design scenarios.", 15, Difficulty.ADVANCED, 4));
        topics.put("Web3 Developer Resume", createTopic(jr, "Web3 Developer Resume", "Formatting solidity, web3.js skills and deployed dApp links.", 10, Difficulty.BEGINNER, 5));

        createResource(topics.get("Cryptography Basics"), "Cryptography Full Course", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=N3bJn0n9G3o", "6 hours", Difficulty.BEGINNER, true, "YouTube");
        createResource(topics.get("Solidity Programming"), "Solidity & Smart Contracts Complete Course", RoadmapResourceType.COURSE, "https://www.udemy.com/course/solidity-smart-contracts-kickstart/", "18 hours", Difficulty.INTERMEDIATE, false, "Udemy");

        addDependency(topics, "Blockchain Architecture", "Cryptography Basics");
        addDependency(topics, "Solidity Programming", "Blockchain Architecture");
        addDependency(topics, "Hardhat Development Suite", "Solidity Programming");

        createProject(track, "Custom ERC-20 Token & ICO", "An ERC-20 compliant utility token and an Initial Coin Offering smart contract.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/erc20-token", Arrays.asList(topics.get("Solidity Programming"), topics.get("DeFi & Tokens")));
        createProject(track, "NFT Marketplace dApp", "A marketplace contract supporting ERC-721 token listings, purchases, and bidding with React frontend.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/nft-marketplace", Arrays.asList(topics.get("Solidity Programming"), topics.get("dApp Frontend Dev"), topics.get("DeFi & Tokens")));
        createProject(track, "Decentralized Voting System", "A secure voting smart contract preventing double-voting, tested thoroughly on Hardhat.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/dapp-voting", Arrays.asList(topics.get("Solidity Programming"), topics.get("Hardhat Development Suite")));
    }

    private void seedCloudEngineer() {
        CareerTrack track = createTrack("Cloud Engineer", "Build, configure, and manage high-availability infrastructure on AWS, Azure, or Google Cloud Platform.", "☁️", 8, DemandLevel.HIGH);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("Linux Basics Cloud", createTopic(f, "Linux Basics Cloud", "Commands, filesystem navigation, users permissions, cron.", 15, Difficulty.BEGINNER, 1));
        topics.put("Computer Networks Cloud", createTopic(f, "Computer Networks Cloud", "IP routing, DNS, load balancers, OSI model, ports.", 20, Difficulty.BEGINNER, 2));
        topics.put("Virtualization Basics", createTopic(f, "Virtualization Basics", "Hypervisors, VMs vs containers, CPU/RAM allocations.", 15, Difficulty.BEGINNER, 3));
        topics.put("Cloud Git Basics", createTopic(f, "Cloud Git Basics", "Basic git operations, storing cloud config templates.", 10, Difficulty.BEGINNER, 4));
        topics.put("SSH & Keypairs Cloud", createTopic(f, "SSH & Keypairs Cloud", "Generating keys, configuring ssh-agent, using keys for cloud instances access.", 10, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Cloud Fundamentals", createTopic(c, "Cloud Fundamentals", "Global infrastructure, regions, availability zones, billing.", 20, Difficulty.BEGINNER, 1));
        topics.put("Cloud Compute Services", createTopic(c, "Cloud Compute Services", "AWS EC2 instances, provisioning, machine images, keys.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Cloud Storage (S3)", createTopic(c, "Cloud Storage (S3)", "Object storage configurations, buckets, policies, lifecycles.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("IAM & Cloud Security", createTopic(c, "IAM & Cloud Security", "Users, groups, policies, roles, least privilege setups.", 25, Difficulty.INTERMEDIATE, 4));
        topics.put("AWS CLI tools", createTopic(c, "AWS CLI tools", "Configuring credentials, executing cloud operations via terminal.", 15, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Serverless (Lambda)", createTopic(a, "Serverless (Lambda)", "Serverless architecture, triggers, API Gateway, cloud functions.", 25, Difficulty.INTERMEDIATE, 1));
        topics.put("Infrastructure as Code TF", createTopic(a, "Infrastructure as Code TF", "Writing Terraform code, workspaces, provider configs.", 30, Difficulty.ADVANCED, 2));
        topics.put("Cloud Networking (VPC)", createTopic(a, "Cloud Networking (VPC)", "Subnets, internet gateways, route tables, security groups.", 25, Difficulty.ADVANCED, 3));
        topics.put("Auto-scaling Systems", createTopic(a, "Auto-scaling Systems", "Horizontal/vertical scaling, elastic load balancing.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Docker for Cloud Engineers", createTopic(a, "Docker for Cloud Engineers", "Writing Dockerfiles, building container images, deploying to ECS/EKS.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Static Site Hosting S3", createTopic(p, "Static Site Hosting S3", "Hosting websites on S3 buckets behind CloudFront.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Lambda REST API setup", createTopic(p, "Lambda REST API setup", "Configuring serverless APIs writing to databases.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("HA Setup Terraform", createTopic(p, "HA Setup Terraform", "Terraform layouts spawning scaling instance groups.", 25, Difficulty.ADVANCED, 3));
        topics.put("VPC Configuration Lab", createTopic(p, "VPC Configuration Lab", "Configuring private subnets accessing NAT gateways.", 20, Difficulty.INTERMEDIATE, 4));
        topics.put("Terraform remote state", createTopic(p, "Terraform remote state", "Configuring S3 backend with DynamoDB locking mechanisms.", 15, Difficulty.ADVANCED, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Cloud Design Patterns Qs", createTopic(ip, "Cloud Design Patterns Qs", "Explaining caching, CDN, multi-region database replication.", 20, Difficulty.ADVANCED, 1));
        topics.put("Cloud Cost Optimization", createTopic(ip, "Cloud Cost Optimization", "AWS budgets, spot instances, sizing configurations.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("AWS Security best practices", createTopic(ip, "AWS Security best practices", "Root account security, IAM locks, network ACLs.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("Troubleshooting VM connections", createTopic(ip, "Troubleshooting VM connections", "Diagnosing SSH timeouts, security groups blockers.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Troubleshooting VPC routing", createTopic(ip, "Troubleshooting VPC routing", "Answering subnet routing configuration issues, NAT gateways blockers.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("AWS Solutions Architect prep", createTopic(jr, "AWS Solutions Architect prep", "Studying mock exams for AWS certifications.", 25, Difficulty.ADVANCED, 1));
        topics.put("Cloud Engineer Portfolio", createTopic(jr, "Cloud Engineer Portfolio", "Documenting Terraform configurations and cost analytics.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Resume cloud optimization", createTopic(jr, "Resume cloud optimization", "Listing certifications, high-availability projects.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Cloud Architecture", createTopic(jr, "Mock Cloud Architecture", "Simulating whiteboard cloud layout interviews.", 15, Difficulty.ADVANCED, 4));
        topics.put("Cloud Resume Challenge", createTopic(jr, "Cloud Resume Challenge", "Publishing dynamic resume server layouts connecting to database.", 20, Difficulty.INTERMEDIATE, 5));

        createResource(topics.get("Cloud Fundamentals"), "AWS Certified Cloud Practitioner Course", RoadmapResourceType.COURSE, "https://www.udemy.com/course/aws-certified-cloud-practitioner-training-course/", "15 hours", Difficulty.BEGINNER, false, "Udemy");
        createResource(topics.get("Infrastructure as Code TF"), "Terraform Course for Beginners", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=SLB_c_ayRMo", "4 hours", Difficulty.INTERMEDIATE, true, "YouTube");

        addDependency(topics, "Cloud Compute Services", "Linux Basics Cloud");
        addDependency(topics, "Cloud Compute Services", "Cloud Fundamentals");
        addDependency(topics, "Cloud Storage (S3)", "Cloud Fundamentals");

        createProject(track, "High-Availability Web Application", "An Auto Scaling Group of EC2 instances behind an Application Load Balancer with Multi-AZ RDS MySQL.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/aws-ha-web", Arrays.asList(topics.get("Cloud Compute Services"), topics.get("Auto-scaling Systems")));
        createProject(track, "Serverless REST API Engine", "An API using AWS Lambda, API Gateway, and DynamoDB for quick serverless database reads.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/aws-serverless", Arrays.asList(topics.get("Serverless (Lambda)")));
        createProject(track, "Multi-region Cloud Backup Setup", "Automated Python scripts using boto3 triggering scheduled backups across AWS regions.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/aws-backups", Arrays.asList(topics.get("Cloud Compute Services"), topics.get("Cloud Storage (S3)")));
    }

    private void seedGameDeveloper() {
        CareerTrack track = createTrack("Game Developer", "Design and implement 2D and 3D games using Unity, Unreal Engine, C#, and C++.", "🎮", 10, DemandLevel.MEDIUM);
        if (track == null) return;
        Map<String, RoadmapStage> stages = createStages(track);
        Map<String, RoadmapTopic> topics = new HashMap<>();

        RoadmapStage f = stages.get("Foundation");
        topics.put("C# Programming Unity", createTopic(f, "C# Programming Unity", "Variables, classes, lists, loops, delegates, events in C#.", 20, Difficulty.BEGINNER, 1));
        topics.put("Math for Game Dev", createTopic(f, "Math for Game Dev", "Vectors, matrices, quaternions, coordinate systems.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Git for Game Dev", createTopic(f, "Git for Game Dev", "Git configurations for large assets (LFS), Unity gitignores.", 10, Difficulty.BEGINNER, 3));
        topics.put("Game Loop Concepts", createTopic(f, "Game Loop Concepts", "Understanding update cycles, input polling, and frame rates.", 15, Difficulty.BEGINNER, 4));
        topics.put("Vector Math practice", createTopic(f, "Vector Math practice", "Calculating distances, angles, normalize coordinates operations.", 15, Difficulty.BEGINNER, 5));

        RoadmapStage c = stages.get("Core Skills");
        topics.put("Unity Engine Basics", createTopic(c, "Unity Engine Basics", "GameObjects, Components, Prefabs, Scenes, scripting basics.", 30, Difficulty.INTERMEDIATE, 1));
        topics.put("2D/3D Physics", createTopic(c, "2D/3D Physics", "Rigidbodies, colliders, triggers, raycasting, physics materials.", 25, Difficulty.INTERMEDIATE, 2));
        topics.put("Input Systems", createTopic(c, "Input Systems", "Traditional key bindings vs Unity's New Input System.", 15, Difficulty.INTERMEDIATE, 3));
        topics.put("Audio & Asset import", createTopic(c, "Audio & Asset import", "Managing sprites, 3D models, audio clips, UI scaling.", 15, Difficulty.BEGINNER, 4));
        topics.put("Unity Animation Controllers", createTopic(c, "Unity Animation Controllers", "Setting up blend trees, transition parameters, importing skeletal animations.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage a = stages.get("Advanced Skills");
        topics.put("Game AI Systems", createTopic(a, "Game AI Systems", "NavMesh pathfinding, state machines, behavior trees.", 30, Difficulty.ADVANCED, 1));
        topics.put("Shader & Particle Graph", createTopic(a, "Shader & Particle Graph", "Creating custom visual effects, materials, and particle emissions.", 25, Difficulty.ADVANCED, 2));
        topics.put("Multiplayer Networking", createTopic(a, "Multiplayer Networking", "Client-server architecture, state sync using Unity Netcode.", 35, Difficulty.ADVANCED, 3));
        topics.put("Mobile Game Optimization", createTopic(a, "Mobile Game Optimization", "Draw calls, profiling GPU, memory management, garbage collection.", 20, Difficulty.ADVANCED, 4));
        topics.put("ScriptableObjects Architecture", createTopic(a, "ScriptableObjects Architecture", "Designing modular UI and data tables using ScriptableObjects.", 20, Difficulty.INTERMEDIATE, 5));

        RoadmapStage p = stages.get("Projects");
        topics.put("Player Controller script", createTopic(p, "Player Controller script", "Writing rigid-body movement, jumping, animations controller.", 20, Difficulty.INTERMEDIATE, 1));
        topics.put("Inventory System Dev", createTopic(p, "Inventory System Dev", "Structuring scriptable objects holding items, GUI layouts.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Level Design layouts", createTopic(p, "Level Design layouts", "Building scenes, adding lights, baking navigation meshes.", 15, Difficulty.INTERMEDIATE, 3));
        topics.put("Optimizing Draw Calls", createTopic(p, "Optimizing Draw Calls", "Static batching, texture atlases configurations.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Audio Managers setup", createTopic(p, "Audio Managers setup", "Creating audio mixers, volume controls, SFX dynamic play triggers.", 12, Difficulty.BEGINNER, 5));

        RoadmapStage ip = stages.get("Interview Preparation");
        topics.put("Game Optimization Qs", createTopic(ip, "Game Optimization Qs", "GC allocations, object pooling, physics update overhead.", 20, Difficulty.ADVANCED, 1));
        topics.put("C# Memory Management Qs", createTopic(ip, "C# Memory Management Qs", "Value vs reference types, stack vs heap, structs.", 15, Difficulty.INTERMEDIATE, 2));
        topics.put("Math Vector Operations", createTopic(ip, "Math Vector Operations", "Dot product, cross product, normalizations calculations.", 20, Difficulty.INTERMEDIATE, 3));
        topics.put("OOP in Unity Qs", createTopic(ip, "OOP in Unity Qs", "Scriptable objects vs Monobehaviours, components composition.", 15, Difficulty.INTERMEDIATE, 4));
        topics.put("Garbage collection in Unity", createTopic(ip, "Garbage collection in Unity", "Explaining heap allocation triggers, object pooling to bypass GC.", 20, Difficulty.ADVANCED, 5));

        RoadmapStage jr = stages.get("Job Ready");
        topics.put("Playable Itch.io page", createTopic(jr, "Playable Itch.io page", "Building games to WebGL and hosting free demos.", 15, Difficulty.INTERMEDIATE, 1));
        topics.put("Game Jam Submissions", createTopic(jr, "Game Jam Submissions", "Creating games under 48-hour jam constraints.", 20, Difficulty.INTERMEDIATE, 2));
        topics.put("Game Developer Resume", createTopic(jr, "Game Developer Resume", "Linking game trailers, clean repo codes.", 10, Difficulty.BEGINNER, 3));
        topics.put("Mock Game Design Screen", createTopic(jr, "Mock Game Design Screen", "Discussing mechanics scaling, system structures.", 15, Difficulty.ADVANCED, 4));
        topics.put("Itch.io page design", createTopic(jr, "Itch.io page design", "Building thumbnails, formatting markdown layouts, hosting game builds.", 10, Difficulty.BEGINNER, 5));

        createResource(topics.get("C# Programming Unity"), "C# Programming for Unity Game Development", RoadmapResourceType.COURSE, "https://www.coursera.org/specializations/programming-unity-game-development", "15 hours", Difficulty.BEGINNER, true, "Coursera");
        createResource(topics.get("Unity Engine Basics"), "Unity Game Development Course", RoadmapResourceType.VIDEO, "https://www.youtube.com/watch?v=gB1F9G0JXOo", "7 hours", Difficulty.INTERMEDIATE, true, "YouTube");

        addDependency(topics, "Math for Game Dev", "C# Programming Unity");
        addDependency(topics, "Unity Engine Basics", "C# Programming Unity");
        addDependency(topics, "2D/3D Physics", "Unity Engine Basics");

        createProject(track, "2D Platformer Game", "A complete 2D side-scroller game with enemies, collectible coins, double jumping, and UI overlay.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/2d-platformer", Arrays.asList(topics.get("Unity Engine Basics"), topics.get("2D/3D Physics")));
        createProject(track, "3D First-Person Shooter", "A 3D FPS game featuring basic AI pathfinding, gun reloading mechanics, and wave spawning systems.", Difficulty.ADVANCED, "3 weeks", "https://github.com/example/3d-fps", Arrays.asList(topics.get("Unity Engine Basics"), topics.get("Game AI Systems"), topics.get("2D/3D Physics")));
        createProject(track, "Local Multiplayer Arena", "A local multiplayer brawler with customized controllers utilizing the new Unity input system.", Difficulty.INTERMEDIATE, "2 weeks", "https://github.com/example/multiplayer-brawler", Arrays.asList(topics.get("Unity Engine Basics"), topics.get("Input Systems")));
    }

    private void createJob(String company, String role, String location, String description, String salary, String applyLink, String source, String jobType, String requiredSkills) {
        if (jobRepository.existsByApplyLink(applyLink)) {
            return;
        }
        Job job = new Job(null, company, role, location, description, salary, applyLink, source, jobType, LocalDateTime.now(), requiredSkills);
        jobRepository.save(job);
    }

    private void seedJobs() {
        System.out.println("Seeding Jobs for all 14 tracks...");
        
        // 1. Java Full Stack
        createJob("TechCorp", "Junior Java Full Stack Developer", "Bangalore, India", "We are looking for a Java Full Stack Developer to build enterprise web applications.", "$60,000", "https://www.linkedin.com/jobs", "Adzuna", "Full-time", "Java Basics, OOPs, Spring Boot, Hibernate, SQL");
        createJob("FinTech Solutions", "Senior Java Engineer", "Mumbai, India", "Lead our backend services development using Spring Boot and Hibernate.", "$120,000", "https://careers.google.com", "LinkedIn", "Full-time", "Java Basics, OOPs, Spring Boot, SQL");
        createJob("StartupHub", "Full Stack Developer", "Remote", "Join a fast-paced team building Java backend and React frontend solutions.", "$80,000", "https://github.com/about/careers", "Indeed", "Contract", "Java Basics, Spring Boot, React, SQL");

        // 2. Python Full Stack
        createJob("WebScale", "Python Full Stack Developer", "Delhi, India", "Build scalable web applications using Django and React.", "$70,000", "https://www.ycombinator.com/jobs", "Adzuna", "Full-time", "Python Basics, Django, Flask, REST APIs, PostgreSQL");
        createJob("PyConsulting", "Django Backend Developer", "Remote", "Develop API backends and microservices in Python.", "$90,000", "https://www.indeed.com", "LinkedIn", "Full-time", "Python Basics, Django, REST APIs, PostgreSQL");
        createJob("CodeLabs", "Junior Python Developer", "Bangalore, India", "Support backend features writing Python scripts and API integrations.", "$50,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "Python Basics, Flask, PostgreSQL");

        // 3. Frontend Developer
        createJob("DesignStudio", "Frontend React Developer", "San Francisco, USA", "Create stunning user experiences with React, TypeScript, and Tailwind CSS.", "$110,000", "https://www.linkedin.com/jobs", "LinkedIn", "Full-time", "HTML & CSS, JavaScript, React, TypeScript, Tailwind CSS");
        createJob("ProductCo", "Senior Frontend Engineer", "Remote", "Lead our product frontend development using Next.js and TypeScript.", "$140,000", "https://careers.google.com", "Adzuna", "Full-time", "JavaScript, React, TypeScript, HTML & CSS");
        createJob("AppWorks", "Junior Web Developer", "Austin, USA", "Implement web page layouts using JavaScript, HTML, and CSS.", "$65,000", "https://github.com/about/careers", "Indeed", "Internship", "HTML & CSS, JavaScript, React");

        // 4. Backend Developer
        createJob("DataStream", "Backend Node.js Engineer", "Seattle, USA", "Build and scale high-throughput real-time APIs with Node.js.", "$120,000", "https://www.ycombinator.com/jobs", "LinkedIn", "Full-time", "Node.js, Express.js, SQL & NoSQL, Redis, Docker");
        createJob("CloudCore", "Backend Software Engineer", "Remote", "Work on distributed systems and microservices backend APIs.", "$130,000", "https://www.indeed.com", "Adzuna", "Full-time", "Node.js, SQL & NoSQL, Docker, Redis");
        createJob("ByteApps", "Junior Backend Developer", "New York, USA", "Learn and build express APIs and write SQL migrations.", "$75,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "Node.js, Express.js, SQL & NoSQL");

        // 5. DevOps Engineer
        createJob("OpsFirst", "Cloud DevOps Engineer", "Chicago, USA", "Manage multi-cloud infrastructure deployment with Kubernetes and Docker.", "$130,000", "https://www.linkedin.com/jobs", "LinkedIn", "Full-time", "Linux & Bash, Git & GitHub, Docker, Kubernetes, CI/CD");
        createJob("SaaSify", "Site Reliability Engineer", "Remote", "Ensure system reliability, build CI/CD pipelines, and monitor alerts.", "$145,000", "https://careers.google.com", "Adzuna", "Full-time", "Linux & Bash, Docker, Kubernetes, CI/CD");
        createJob("TechServices", "Junior DevOps Support", "London, UK", "Support deployment scripting and source control administration.", "$70,000", "https://github.com/about/careers", "Indeed", "Full-time", "Linux & Bash, Git & GitHub, Docker");

        // 6. Data Scientist
        createJob("InsightCorp", "Data Scientist", "Boston, USA", "Query databases, extract features, and build machine learning models.", "$125,000", "https://www.ycombinator.com/jobs", "LinkedIn", "Full-time", "Python for Data Science, Pandas & NumPy, Data Visualization, Machine Learning Basics, SQL");
        createJob("AnalyticsLabs", "Data Analyst", "Remote", "Write SQL, clean data, and construct business reports.", "$85,000", "https://www.indeed.com", "Adzuna", "Full-time", "Python for Data Science, Pandas & NumPy, Data Visualization, SQL");
        createJob("HealthAI", "Senior Data Scientist", "New York, USA", "Build predictive models on medical data using Python and SQL.", "$160,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "Python for Data Science, Machine Learning Basics, SQL");

        // 7. AI/ML Engineer
        createJob("DeepTech", "Machine Learning Research Engineer", "Toronto, Canada", "Implement and evaluate state-of-the-art computer vision models.", "$140,000", "https://www.linkedin.com/jobs", "LinkedIn", "Full-time", "Linear Algebra & Calculus, Neural Networks, TensorFlow & PyTorch, NLP, Computer Vision");
        createJob("CognitiveAI", "AI Engineer", "Remote", "Train and deploy deep learning models and custom NLP architectures.", "$150,000", "https://careers.google.com", "Adzuna", "Full-time", "Neural Networks, TensorFlow & PyTorch, NLP");
        createJob("VisionCorp", "Computer Vision Specialist", "Berlin, Germany", "Develop real-time image processing systems with OpenCV and PyTorch.", "$115,000", "https://github.com/about/careers", "Indeed", "Full-time", "Neural Networks, TensorFlow & PyTorch, Computer Vision");

        // 8. Python with AI/ML
        createJob("MLSolutions", "Python AI/ML Developer", "Singapore", "Deploy supervised and unsupervised learning algorithms in production.", "$110,000", "https://www.ycombinator.com/jobs", "LinkedIn", "Full-time", "Python Programming, Scikit-Learn, Supervised Learning, Unsupervised Learning, Deep Learning");
        createJob("PredictiveCo", "Data Scientist - ML Focus", "Remote", "Develop Scikit-Learn pipelines and validate model predictions.", "$115,000", "https://www.indeed.com", "Adzuna", "Full-time", "Python Programming, Scikit-Learn, Supervised Learning");
        createJob("SmartSystems", "Junior ML Engineer", "Sydney, Australia", "Help automate model training and validation using Python.", "$80,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "Python Programming, Scikit-Learn, Deep Learning");

        // 9. Android Developer
        createJob("Mobility", "Native Android Developer", "Amsterdam, Netherlands", "Build beautiful Android application flows using Kotlin and Jetpack Compose.", "$100,000", "https://www.linkedin.com/jobs", "LinkedIn", "Full-time", "Kotlin Basics, Android Architecture, Jetpack Compose, Retrofit, Room Database");
        createJob("AppStudio", "Android Software Engineer", "Remote", "Maintain legacy codebase and write new features in Kotlin.", "$110,000", "https://careers.google.com", "Adzuna", "Full-time", "Kotlin Basics, Android Architecture, Retrofit, Room Database");
        createJob("DeliveryCo", "Junior Android Programmer", "Dallas, USA", "Implement screens and integrate network REST endpoints.", "$70,000", "https://github.com/about/careers", "Indeed", "Full-time", "Kotlin Basics, Jetpack Compose, Retrofit");

        // 10. Flutter Developer
        createJob("CrossPlatform", "Flutter Developer", "London, UK", "Build high-performance cross-platform apps using Dart and State Management.", "$90,000", "https://www.ycombinator.com/jobs", "LinkedIn", "Full-time", "Dart Programming, Flutter Widgets, State Management, Firebase Integration, Flutter Web");
        createJob("GigEconomy", "Flutter App Developer", "Remote", "Fast development of user interfaces and firebase backends.", "$95,000", "https://www.indeed.com", "Adzuna", "Full-time", "Dart Programming, Flutter Widgets, State Management, Firebase Integration");
        createJob("SwiftTech", "Junior Cross-Platform Developer", "Toronto, Canada", "Assist in writing reusable UI widgets and connecting REST APIs.", "$60,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "Dart Programming, Flutter Widgets, State Management");

        // 11. Cybersecurity Engineer
        createJob("SecureIT", "Security Operations Analyst", "Washington, USA", "Monitor networks, encrypt communications, and perform risk analysis.", "$115,000", "https://www.linkedin.com/jobs", "LinkedIn", "Full-time", "Networking Fundamentals, Cryptography, Ethical Hacking, Application Security, Penetration Testing");
        createJob("CyberDefense", "Penetration Tester", "Remote", "Conduct application security audits and network vulnerability testing.", "$130,000", "https://careers.google.com", "Adzuna", "Full-time", "Networking Fundamentals, Cryptography, Ethical Hacking, Penetration Testing");
        createJob("GlobalTrust", "Security Engineer", "Tokyo, Japan", "Ensure cryptographic controls and networking protocols are configured correctly.", "$110,000", "https://github.com/about/careers", "Indeed", "Full-time", "Networking Fundamentals, Cryptography, Application Security");

        // 12. Blockchain Developer
        createJob("DeFiProtocol", "Blockchain Smart Contract Engineer", "Zug, Switzerland", "Develop and audit Solidity smart contracts on the Ethereum blockchain.", "$150,000", "https://www.ycombinator.com/jobs", "LinkedIn", "Full-time", "Cryptography, Smart Contracts, Solidity, Ethereum, Web3.js");
        createJob("Web3Labs", "Blockchain Developer", "Remote", "Integrate Web3.js or Ethers.js with React applications and Solidity backends.", "$135,000", "https://www.indeed.com", "Adzuna", "Full-time", "Cryptography, Smart Contracts, Solidity, Web3.js");
        createJob("TokenCo", "Junior Solidity Developer", "Remote", "Assist in creating ERC20 tokens and writing smart contract tests.", "$90,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "Smart Contracts, Solidity, Ethereum");

        // 13. Cloud Engineer
        createJob("EnterpriseCloud", "Cloud Infrastructure Engineer", "Atlanta, USA", "Design serverless architectures and manage AWS environments via Terraform.", "$130,000", "https://www.linkedin.com/jobs", "LinkedIn", "Full-time", "Cloud Fundamentals, AWS Essentials, Serverless Architecture, Cloud Security, Terraform");
        createJob("SaaSCloud", "AWS Cloud Architect", "Remote", "Develop secure, cost-effective infrastructure architectures using AWS.", "$155,000", "https://careers.google.com", "Adzuna", "Full-time", "Cloud Fundamentals, AWS Essentials, Cloud Security, Serverless Architecture");
        createJob("StackBuilders", "Junior Cloud Associate", "Denver, USA", "Deploy infrastructure blueprints and manage user permissions.", "$80,000", "https://github.com/about/careers", "Indeed", "Full-time", "Cloud Fundamentals, AWS Essentials, Terraform");

        // 14. Game Developer
        createJob("EpicGamesCorp", "Gameplay Programmer", "Cary, USA", "Develop real-time physics and shader pipelines using C++ and Unreal Engine.", "$110,000", "https://www.ycombinator.com/jobs", "LinkedIn", "Full-time", "C++ Programming, Unity Engine, Unreal Engine, Game Physics, Shader Programming");
        createJob("IndieStudio", "Unity Game Developer", "Remote", "Create interactive gameplay scripts and integrate game physics engines.", "$85,000", "https://www.indeed.com", "Adzuna", "Full-time", "C++ Programming, Unity Engine, Game Physics");
        createJob("ConsoleGames", "Rendering Programmer", "Seattle, USA", "Optimize graphics pipelines and write custom shaders.", "$130,000", "https://wellfound.com/jobs", "Indeed", "Full-time", "C++ Programming, Unreal Engine, Shader Programming");

        System.out.println("Jobs seeded successfully!");
    }

    private void seedAssessments() {
        System.out.println("Seeding Assessments for all 14 tracks...");
        List<RoadmapTopic> topics = topicRepository.findAll();
        List<Assessment> newAssessments = new ArrayList<>();

        for (RoadmapTopic topic : topics) {
            if (assessmentRepository.findByTopicId(topic.getId()).isPresent()) {
                continue;
            }

            String topicName = topic.getTopicName();
            boolean isQuiz = topic.getId() % 2 == 0;

            Assessment assessment;
            if (isQuiz) {
                String quizJson = String.format(
                    "[" +
                    "  {" +
                    "    \"question\": \"What is the primary focus of %s?\"," +
                    "    \"options\": [\"Core concepts and implementation\", \"Unrelated database structures\", \"Operating system kernels\", \"Network hardware specs\"]," +
                    "    \"correctAnswer\": \"Core concepts and implementation\"" +
                    "  }," +
                    "  {" +
                    "    \"question\": \"Which of the following is correct regarding %s?\"," +
                    "    \"options\": [\"It is a key milestone in the career path\", \"It should be skipped completely\", \"It is only used in frontend layouts\", \"It is obsolete\"]," +
                    "    \"correctAnswer\": \"It is a key milestone in the career path\"" +
                    "  }" +
                    "]",
                    topicName, topicName
                );

                assessment = Assessment.builder()
                    .topic(topic)
                    .title("Quiz: " + topicName)
                    .description("Test your theoretical understanding of " + topicName + ".")
                    .type(AssessmentType.QUIZ)
                    .passingScore(50)
                    .totalQuestions(2)
                    .questionsBankJson(quizJson)
                    .build();
            } else {
                String codingJson = String.format(
                    "{" +
                    "  \"problemDescription\": \"Write a simple program or return string for %s that outputs: 'Success: %s'.\"," +
                    "  \"expectedOutput\": \"Success: %s\"" +
                    "}",
                    topicName, topicName, topicName
                );

                assessment = Assessment.builder()
                    .topic(topic)
                    .title("Coding Check: " + topicName)
                    .description("Verify your practical output for " + topicName + ".")
                    .type(AssessmentType.CODING)
                    .passingScore(100)
                    .totalQuestions(1)
                    .questionsBankJson(codingJson)
                    .build();
            }

            newAssessments.add(assessment);
        }

        if (!newAssessments.isEmpty()) {
            assessmentRepository.saveAll(newAssessments);
            System.out.println("Successfully seeded " + newAssessments.size() + " assessments.");
        } else {
            System.out.println("All assessments already seeded.");
        }
    }

    private void seedSkillsAndTrackMappings() {
        System.out.println("====== SEEDING SKILLS AND CAREER TRACK MAPPINGS (PHASE 2) ======");
        List<RoadmapTopic> topics = topicRepository.findAll();
        Map<String, Skill> skillCache = new HashMap<>();

        // Load existing skills into cache
        List<Skill> existingSkills = skillRepository.findAll();
        for (Skill s : existingSkills) {
            skillCache.put(s.getSkillName().toLowerCase(), s);
        }

        for (RoadmapTopic topic : topics) {
            String topicName = topic.getTopicName();
            CareerTrack track = topic.getStage().getCareerTrack();

            Skill skill = skillCache.get(topicName.toLowerCase());
            if (skill == null) {
                skill = Skill.builder()
                        .skillName(topicName)
                        .category(track.getName())
                        .careerTracks(new ArrayList<>(Collections.singletonList(track)))
                        .build();
                skill = skillRepository.save(skill);
                skillCache.put(topicName.toLowerCase(), skill);
            } else {
                boolean alreadyMapped = skill.getCareerTracks().stream()
                        .anyMatch(t -> t.getId().equals(track.getId()));
                if (!alreadyMapped) {
                    skill.getCareerTracks().add(track);
                    skill = skillRepository.save(skill);
                    skillCache.put(topicName.toLowerCase(), skill);
                }
            }
        }
        System.out.println("Successfully seeded and mapped " + skillCache.size() + " skills to their career tracks.");
    }

    private void seedGeneralResources() {
        System.out.println("Seeding general resources for Phase 2...");

        // Java Full Stack -> Java Basics
        seedResource(
            "Java Tutorial for Beginners",
            "https://www.youtube.com/watch?v=grEKMHGYyns",
            "Java Full Stack",
            "Java Basics",
            com.careerpath.student.choose.resource.ResourceType.VIDEO,
            "Introductory tutorial for Java beginners.",
            "2.5 hours",
            com.careerpath.student.choose.resource.DifficultyLevel.BEGINNER,
            true,
            "YouTube"
        );

        seedResource(
            "Deep Dive into Java JVM Memory Management",
            "https://www.oracle.com/java/",
            "Java Full Stack",
            "Java Basics",
            com.careerpath.student.choose.resource.ResourceType.NOTES,
            "This cheat sheet covers the JVM Heap space, Stack space, Metaspace, and GC algorithms. Key points to remember:\n- Heap is shared among threads, Stack is private per thread.\n- Young Generation uses Minor GC (mostly Copying algorithm).\n- Old Generation uses Major GC (Mark-Sweep-Compact).",
            "30 mins",
            com.careerpath.student.choose.resource.DifficultyLevel.INTERMEDIATE,
            true,
            "Oracle Docs"
        );

        seedResource(
            "Java Variables and Control Flow Practice Exercises",
            "https://leetcode.com/",
            "Java Full Stack",
            "Java Basics",
            com.careerpath.student.choose.resource.ResourceType.PRACTICE,
            "Practice these basic exercises on conditional statements, loops, and variable scopes to build a solid foundation.",
            "1 hour",
            com.careerpath.student.choose.resource.DifficultyLevel.BEGINNER,
            true,
            "LeetCode"
        );

        seedResource(
            "Oracle Certified Professional Java SE 17 Developer Guide",
            "https://www.amazon.com/",
            "Java Full Stack",
            "Java Basics",
            com.careerpath.student.choose.resource.ResourceType.BOOK,
            "A comprehensive guide to prepare for Java SE 17 certification. Covers all basic and advanced topics.",
            "40 hours",
            com.careerpath.student.choose.resource.DifficultyLevel.ADVANCED,
            false,
            "Amazon Books"
        );

        // Java Full Stack -> Spring Boot Basics
        seedResource(
            "Spring IoC and Dependency Injection Explained",
            "https://spring.io/guides",
            "Java Full Stack",
            "Spring Boot Basics",
            com.careerpath.student.choose.resource.ResourceType.ARTICLE,
            "Understanding @Component, @Autowired, @Bean, and how the ApplicationContext manages bean life cycles.",
            "15 mins",
            com.careerpath.student.choose.resource.DifficultyLevel.BEGINNER,
            true,
            "Spring.io"
        );

        // Python Full Stack -> Python Programming
        seedResource(
            "Python GIL and Async Programming Cheat Sheet",
            "https://realpython.com/",
            "Python Full Stack",
            "Python Programming",
            com.careerpath.student.choose.resource.ResourceType.NOTES,
            "A summary of how the Global Interpreter Lock (GIL) impacts thread concurrency in Python, and how to use asyncio for non-blocking I/O tasks.",
            "20 mins",
            com.careerpath.student.choose.resource.DifficultyLevel.INTERMEDIATE,
            true,
            "RealPython"
        );

        seedResource(
            "Python Basics Syntax and Datatypes Quiz",
            "https://www.hackerrank.com/",
            "Python Full Stack",
            "Python Programming",
            com.careerpath.student.choose.resource.ResourceType.PRACTICE,
            "Test your knowledge of lists, tuples, dictionaries, list comprehensions, and generator expressions.",
            "45 mins",
            com.careerpath.student.choose.resource.DifficultyLevel.BEGINNER,
            true,
            "HackerRank"
        );

        // Python Full Stack -> Django Fundamentals
        seedResource(
            "Django ORM Optimization Cheat Sheet",
            "https://docs.djangoproject.com/",
            "Python Full Stack",
            "Django Fundamentals",
            com.careerpath.student.choose.resource.ResourceType.NOTES,
            "Learn how to avoid N+1 query problems using select_related and prefetch_related, and how to inspect database queries.",
            "25 mins",
            com.careerpath.student.choose.resource.DifficultyLevel.INTERMEDIATE,
            true,
            "DjangoProject"
        );

        System.out.println("Finished seeding general resources.");
    }

    private void seedResource(String title, String url, String careerTrack, String topic, com.careerpath.student.choose.resource.ResourceType type, String notes, String duration, com.careerpath.student.choose.resource.DifficultyLevel difficulty, boolean isFree, String platform) {
        if (!resourceRepository.existsByTitleAndCareerTrackAndTopic(title, careerTrack, topic)) {
            com.careerpath.student.choose.resource.Resource r = new com.careerpath.student.choose.resource.Resource();
            r.setTitle(title);
            r.setUrl(url);
            r.setCareerTrack(careerTrack);
            r.setTopic(topic);
            r.setType(type);
            r.setNotes(notes);
            r.setDuration(duration);
            r.setDifficulty(difficulty);
            r.setIsFree(isFree);
            r.setPlatform(platform);
            resourceRepository.save(r);
        }
    }

    private String generateDetailedNotes(String topicName, String trackName, String description, Difficulty difficulty) {
        String level = difficulty != null ? difficulty.name() : "BEGINNER";
        return "# " + topicName + "\n\n" +
               "## Short Description\n" +
               (description != null && !description.isEmpty() ? description : "An essential topic in the " + trackName + " learning pathway.") + "\n\n" +
               "## Learning Objectives\n" +
               "1. Understand the core principles, syntax, and fundamental concepts of " + topicName + ".\n" +
               "2. Design, implement, and deploy features utilizing " + topicName + " in " + level.toLowerCase() + "-level scenarios.\n" +
               "3. Troubleshooting, optimization, and architectural integration associated with " + topicName + ".\n\n" +
               "## Beginner-Friendly Overview\n" +
               "Welcome to the study guide for **" + topicName + "**! Here is a breakdown of what you need to know:\n" +
               "* **What is it?**: " + topicName + " is a key component of " + trackName + " development.\n" +
               "* **Why it matters**: Mastering this topic is critical for building scalable applications, passing technical assessments, and solving real-world engineering challenges.\n" +
               "* **Core Concept**: To work with " + topicName + ", you need to understand its core architecture, life cycle, and integration patterns.\n\n" +
               "## Recommended Learning Resources\n" +
               "* **Official Documentation**: Comprehensive developer guides and API references. (Platform: Official Docs, Status: FREE)\n" +
               "* **Video Crash Course**: Practical walk-throughs and coding demonstrations. (Platform: YouTube/Internal, Status: FREE)\n" +
               "* **Comprehensive Interactive Tutorial**: Hands-on sandbox exercises and quizzes. (Platform: Portal, Status: FREE)\n\n" +
               "## Practice Tasks\n" +
               "1. **Hello World / Setup**: Create a clean environment and run a basic implementation of " + topicName + ".\n" +
               "2. **Intermediate Integration**: Build a mini-application or service that integrates " + topicName + " with a database or API.\n" +
               "3. **Debugging / Troubleshooting**: Write unit tests to verify the behavior of your " + topicName + " code and handle common error states.\n\n" +
               "## Extension Resources\n" +
               "* **Advanced Patterns**: Scale-out configurations, performance tuning, and design patterns.\n" +
               "* **Production Deployment**: Containerizing, securing, and hosting " + topicName + " in cloud environments.\n\n" +
               "## Notes\n" +
               "*Write your own notes and observations here as you study...*\n";
    }

    private void seedDefaultResourcesForAllTopics() {
        System.out.println("Seeding default resources for all topics across 14 tracks...");
        List<RoadmapTopic> topics = topicRepository.findAll();
        int count = 0;
        for (RoadmapTopic topic : topics) {
            String topicName = topic.getTopicName();
            String trackName = topic.getStage().getCareerTrack().getName();
            if (!resourceRepository.existsByTitleAndCareerTrackAndTopic(topicName, trackName, topicName)) {
                com.careerpath.student.choose.resource.Resource r = new com.careerpath.student.choose.resource.Resource();
                r.setTitle(topicName);
                r.setUrl("");
                r.setCareerTrack(trackName);
                r.setTopic(topicName);
                r.setType(com.careerpath.student.choose.resource.ResourceType.ARTICLE);

                // Map Difficulty
                com.careerpath.student.choose.resource.DifficultyLevel diffLevel;
                if (topic.getDifficulty() == Difficulty.BEGINNER) {
                    diffLevel = com.careerpath.student.choose.resource.DifficultyLevel.BEGINNER;
                } else if (topic.getDifficulty() == Difficulty.ADVANCED) {
                    diffLevel = com.careerpath.student.choose.resource.DifficultyLevel.ADVANCED;
                } else {
                    diffLevel = com.careerpath.student.choose.resource.DifficultyLevel.INTERMEDIATE;
                }
                r.setDifficulty(diffLevel);
                r.setIsFree(true);
                r.setPlatform("Internal Portal");
                r.setDescription(topic.getDescription());
                r.setDisplayOrder(topic.getDisplayOrder());
                r.setDuration(topic.getEstimatedHours() != null ? topic.getEstimatedHours() + " hours" : "Self-paced");

                String noteContent = generateDetailedNotes(topicName, trackName, topic.getDescription(), topic.getDifficulty());
                r.setNotes(noteContent);
                resourceRepository.save(r);
                count++;
            }
        }
        System.out.println("Seeded " + count + " default topic resources.");
    }
}


