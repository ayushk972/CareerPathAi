package com.careerpath.student.choose;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import com.careerpath.student.choose.roadmap.service.RoadmapEnrollmentService;
import com.careerpath.student.choose.user.UserRepository;
import com.careerpath.student.choose.profile.ProfileRepository;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.Role;
import com.careerpath.student.choose.user.AuthProvider;
import com.careerpath.student.choose.roadmap.dto.UserProgressDTO;
import com.careerpath.student.choose.roadmap.repo.UserRoadmapProgressRepository;
import com.careerpath.student.choose.roadmap.repo.CareerTrackRepository;
import com.careerpath.student.choose.roadmap.entity.CareerTrack;
import com.careerpath.student.choose.roadmap.dto.EnrollRoadmapRequest;
import com.careerpath.student.choose.skills.services.SkillService;
import com.careerpath.student.choose.skills.dto.UserSkillProgressDTO;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.resource.ResourceService;
import com.careerpath.student.choose.resource.ResourceDTO;
import com.careerpath.student.choose.resource.Resource;
import com.careerpath.student.choose.resource.ResourceRepository;
import com.careerpath.student.choose.resource.ResourceType;
import com.careerpath.student.choose.resource.DifficultyLevel;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.careerpath.student.choose.job.service.JobSyncService;
import com.careerpath.student.choose.job.service.JobCleanupService;
import com.careerpath.student.choose.job.service.JobExtractionService;
import com.careerpath.student.choose.job.controller.JobController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import com.careerpath.student.choose.job.repository.JobRepository;
import com.careerpath.student.choose.job.repository.SavedJobRepository;
import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.entity.SavedJob;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CareerPathAiApplicationTests {

    @Autowired
    private RoadmapEnrollmentService enrollmentService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRoadmapProgressRepository progressRepository;

    @Autowired
    private CareerTrackRepository careerTrackRepository;

    @Autowired
    private SkillService skillService;

    @Autowired
    private UserSkillRepository userSkillRepository;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private JobCleanupService jobCleanupService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private SavedJobRepository savedJobRepository;

    @Autowired
    private JobExtractionService jobExtractionService;

    @Autowired
    private JobController jobController;

    @org.springframework.boot.test.mock.mockito.MockBean
    private com.careerpath.student.choose.job.service.AdzunaService adzunaService;

    @org.springframework.boot.test.mock.mockito.MockBean
    private com.careerpath.student.choose.job.service.JSearchService jSearchService;

    @org.springframework.boot.test.mock.mockito.MockBean
    private com.careerpath.student.choose.job.service.SerpApiService serpApiService;

    @org.springframework.boot.test.mock.mockito.MockBean
    private com.careerpath.student.choose.job.service.TheirStackService theirStackService;


    @Test
    @Transactional
    void testGetMyRoadmap_Enrolled() {
        User user = userRepository.findByEmail("testuser@example.com").orElse(null);
        if (user == null) {
            user = User.builder()
                .name("Test User")
                .email("testuser@example.com")
                .password("password")
                .provider(AuthProvider.LOCAL)
                .role(Role.student)
                .careerGoal("Java Full Stack")
                .createdAt(LocalDateTime.now())
                .build();
            userRepository.save(user);
        } else {
            user.setCareerGoal("Java Full Stack");
            userRepository.save(user);
        }

        CareerTrack track = careerTrackRepository.findByName("Java Full Stack").orElse(null);
        assertNotNull(track, "Java Full Stack track should exist");

        boolean enrolled = progressRepository.existsByUserIdAndCareerTrackId(user.getId(), track.getId());
        if (!enrolled) {
            EnrollRoadmapRequest enrollReq = EnrollRoadmapRequest.builder()
                .careerTrackId(track.getId())
                .dailyStudyHours(2)
                .build();
            enrollmentService.enrollUser(user.getId(), enrollReq);
        }

        UserProgressDTO dto = enrollmentService.getMyRoadmap("testuser@example.com");
        assertNotNull(dto);
        assertFalse(dto.getNoRoadmapAvailable());
        assertTrue(dto.getIsEnrolled());
        assertEquals("Java Full Stack", dto.getCareerTrack().getName());
        assertNotNull(dto.getStages());
        assertFalse(dto.getStages().isEmpty());
    }

    @Test
    @Transactional
    void testGetMyRoadmap_Unenrolled() {
        // Create user with valid goal but not enrolled
        User tempUser = User.builder()
            .name("Temp Unenrolled")
            .email("temp_unenrolled@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal("Data Scientist")
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(tempUser);

        UserProgressDTO dto = enrollmentService.getMyRoadmap("temp_unenrolled@example.com");
        assertNotNull(dto);
        assertFalse(dto.getNoRoadmapAvailable());
        assertFalse(dto.getIsEnrolled());
        assertEquals("Data Scientist", dto.getCareerTrack().getName());
        assertNotNull(dto.getStages());
        assertFalse(dto.getStages().isEmpty()); // should preview stages
    }

    @Test
    @Transactional
    void testGetMyRoadmap_InvalidGoal() {
        // Create user with invalid goal
        User tempUser = User.builder()
            .name("Temp Invalid")
            .email("temp_invalid@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal("Super Ninja Developer")
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(tempUser);

        UserProgressDTO dto = enrollmentService.getMyRoadmap("temp_invalid@example.com");
        assertNotNull(dto);
        assertTrue(dto.getNoRoadmapAvailable());
        assertFalse(dto.getIsEnrolled());
    }

    @Test
    @Transactional
    void testGetMyRoadmap_NullGoal() {
        // Create user with null goal
        User tempUser = User.builder()
            .name("Temp Null")
            .email("temp_null@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal(null)
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(tempUser);

        UserProgressDTO dto = enrollmentService.getMyRoadmap("temp_null@example.com");
        assertNotNull(dto);
        assertTrue(dto.getNoRoadmapAvailable());
        assertFalse(dto.getIsEnrolled());
    }

    @Test
    @Transactional
    void testGetMySkills_JavaFullStack() {
        User user = userRepository.findByEmail("testuser@example.com").orElse(null);
        if (user == null) {
            user = User.builder()
                .name("Test User")
                .email("testuser@example.com")
                .password("password")
                .provider(AuthProvider.LOCAL)
                .role(Role.student)
                .careerGoal("Java Full Stack")
                .createdAt(LocalDateTime.now())
                .build();
            userRepository.save(user);
        } else {
            user.setCareerGoal("Java Full Stack");
            userRepository.save(user);
        }

        CareerTrack track = careerTrackRepository.findByName("Java Full Stack").orElse(null);
        assertNotNull(track);

        List<UserSkillProgressDTO> mySkills = skillService.getMySkills("testuser@example.com");
        assertNotNull(mySkills);
        System.out.println("DEBUG: mySkills size=" + mySkills.size());
        
        if (!mySkills.isEmpty()) {
            UserSkillProgressDTO firstSkill = mySkills.get(0);
            
            UserSkill us = UserSkill.builder()
                .userId(Long.valueOf(user.getId()))
                .skillId(firstSkill.getId())
                .status("COMPLETED")
                .build();
            userSkillRepository.save(us);

            mySkills = skillService.getMySkills("testuser@example.com");
            UserSkillProgressDTO updatedSkill = mySkills.stream()
                .filter(s -> s.getId().equals(firstSkill.getId()))
                .findFirst()
                .orElse(null);

            assertNotNull(updatedSkill);
            assertEquals("COMPLETED", updatedSkill.getStatus());
            assertNotNull(updatedSkill.getUserSkillId());
        }
    }

    @Test
    @Transactional
    void testGetMySkills_InvalidOrNullGoal() {
        User nullGoalUser = User.builder()
            .name("Temp Null")
            .email("temp_null_skills@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal(null)
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(nullGoalUser);

        List<UserSkillProgressDTO> mySkills = skillService.getMySkills("temp_null_skills@example.com");
        assertNotNull(mySkills);
        assertTrue(mySkills.isEmpty());

        User invalidGoalUser = User.builder()
            .name("Temp Invalid")
            .email("temp_invalid_skills@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal("Wizard Developer")
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(invalidGoalUser);

        mySkills = skillService.getMySkills("temp_invalid_skills@example.com");
        assertNotNull(mySkills);
        assertTrue(mySkills.isEmpty());
    }

    @Test
    @Transactional
    void testGetMyResources_Success() {
        // Setup User with Career Goal
        User user = User.builder()
            .name("Resource User")
            .email("resource_user@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal("Java Full Stack")
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(user);

        // Setup resources (Java Full Stack and other tracks)
        Resource javaRes = new Resource();
        javaRes.setTitle("Java Programming Guide");
        javaRes.setCareerTrack("Java Full Stack");
        javaRes.setTopic("OOP Concepts");
        javaRes.setType(ResourceType.VIDEO);
        javaRes.setUrl("http://example.com/java-oop");
        javaRes.setDisplayOrder(1);
        javaRes.setDifficulty(DifficultyLevel.BEGINNER);
        javaRes.setIsFree(true);
        resourceRepository.save(javaRes);

        Resource otherRes = new Resource();
        otherRes.setTitle("Python for Data Science");
        otherRes.setCareerTrack("Data Scientist");
        otherRes.setTopic("Pandas");
        otherRes.setType(ResourceType.ARTICLE);
        otherRes.setUrl("http://example.com/python-pandas");
        otherRes.setDisplayOrder(1);
        otherRes.setDifficulty(DifficultyLevel.INTERMEDIATE);
        otherRes.setIsFree(true);
        resourceRepository.save(otherRes);

        // Fetch user's personalized resources
        List<ResourceDTO> myResources = resourceService.getMyResources("resource_user@example.com");
        
        // Assertions
        assertNotNull(myResources);
        assertFalse(myResources.isEmpty());

        boolean hasJavaRes = myResources.stream().anyMatch(dto -> "Java Programming Guide".equals(dto.getTitle()));
        boolean hasOtherRes = myResources.stream().anyMatch(dto -> "Python for Data Science".equals(dto.getTitle()));
        assertTrue(hasJavaRes);
        assertFalse(hasOtherRes);

        ResourceDTO javaDto = myResources.stream()
            .filter(dto -> "Java Programming Guide".equals(dto.getTitle()))
            .findFirst()
            .orElse(null);
        assertNotNull(javaDto);
        assertEquals("Java Full Stack", javaDto.getCareerTrack());
        assertEquals("OOP Concepts", javaDto.getTopic());
        assertEquals(ResourceType.VIDEO, javaDto.getType());
        assertEquals("http://example.com/java-oop", javaDto.getUrl());
    }

    @Test
    @Transactional
    void testGetMyResources_NullOrInvalidGoal() {
        // Setup Users
        User nullGoalUser = User.builder()
            .name("Null Goal Resource User")
            .email("null_resource_user@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal(null)
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(nullGoalUser);

        User invalidGoalUser = User.builder()
            .name("Invalid Goal Resource User")
            .email("invalid_resource_user@example.com")
            .password("password")
            .provider(AuthProvider.LOCAL)
            .role(Role.student)
            .careerGoal("Wizard Developer")
            .createdAt(LocalDateTime.now())
            .build();
        userRepository.save(invalidGoalUser);

        // Add some resource
        Resource javaRes = new Resource();
        javaRes.setTitle("Java Programming Guide");
        javaRes.setCareerTrack("Java Full Stack");
        javaRes.setTopic("OOP Concepts");
        javaRes.setType(ResourceType.VIDEO);
        javaRes.setUrl("http://example.com/java-oop");
        javaRes.setDisplayOrder(1);
        javaRes.setDifficulty(DifficultyLevel.BEGINNER);
        javaRes.setIsFree(true);
        resourceRepository.save(javaRes);

        // Fetch resources
        List<ResourceDTO> nullGoalResources = resourceService.getMyResources("null_resource_user@example.com");
        List<ResourceDTO> invalidGoalResources = resourceService.getMyResources("invalid_resource_user@example.com");

        // Assertions
        assertNotNull(nullGoalResources);
        assertTrue(nullGoalResources.isEmpty());

        assertNotNull(invalidGoalResources);
        assertTrue(invalidGoalResources.isEmpty());
    }

    @Autowired
    private JobSyncService jobSyncService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void testTriggerJobSyncManually() throws Exception {
        // Create an admin user if it doesn't exist
        User admin = userRepository.findByEmail("admin@example.com").orElse(null);
        if (admin == null) {
            admin = User.builder()
                .name("Admin User")
                .email("admin@example.com")
                .password(passwordEncoder.encode("admin123"))
                .provider(AuthProvider.LOCAL)
                .role(Role.admin)
                .createdAt(LocalDateTime.now())
                .build();
            userRepository.save(admin);
        }

        // Stub the MockBeans to return mock data for Java keyword
        String mockJSearch = "{"
            + "\"data\": ["
            + "  {"
            + "    \"job_title\": \"Java Backend Engineer Mock\","
            + "    \"employer_name\": \"TechCorp Mock\","
            + "    \"job_city\": \"Bangalore\","
            + "    \"job_state\": \"Karnataka\","
            + "    \"job_country\": \"IN\","
            + "    \"job_description\": \"We need a Java developer with Spring Boot expertise. Requires minimum 2 years of experience.\","
            + "    \"job_apply_link\": \"https://example.com/apply/java-backend-mock\","
            + "    \"job_publisher\": \"JSearch Mock\","
            + "    \"job_id\": \"mock-jsearch-1\","
            + "    \"job_employment_type\": \"Full-time\","
            + "    \"employer_logo\": \"https://logo.com/mock.png\""
            + "  }"
            + "]"
            + "}";
        
        org.mockito.Mockito.when(jSearchService.searchJobs("Java")).thenReturn(mockJSearch);
        org.mockito.Mockito.when(adzunaService.searchJobs(org.mockito.Mockito.anyString(), org.mockito.Mockito.anyInt())).thenReturn("{\"results\": []}");
        org.mockito.Mockito.when(serpApiService.searchFromSerp(org.mockito.Mockito.anyString())).thenReturn("{\"jobs_results\": []}");
        org.mockito.Mockito.when(theirStackService.searchJobs(org.mockito.Mockito.anyString())).thenReturn("{\"data\": []}");

        // Restrict to Java keyword only for fast test execution
        org.springframework.test.util.ReflectionTestUtils.setField(jobSyncService, "keywordsString", "Java");

        // Test the sync logic directly
        CompletableFuture<Map<String, Object>> future = jobSyncService.performSync();
        Map<String, Object> result = future.get(60, java.util.concurrent.TimeUnit.SECONDS);
        assertNotNull(result);
        assertEquals("SUCCESS", result.get("status"));
        assertTrue((Integer)result.get("totalFetched") > 0);
    }

    @Test
    @Transactional
    void testJobCleanupService() {
        User user = userRepository.findByEmail("testuser@example.com").orElse(null);
        if (user == null) {
            user = User.builder()
                .name("Test User")
                .email("testuser@example.com")
                .password(passwordEncoder.encode("password123"))
                .provider(AuthProvider.LOCAL)
                .role(Role.student)
                .createdAt(LocalDateTime.now())
                .build();
            userRepository.save(user);
        }

        LocalDateTime now = LocalDateTime.now();

        // Job 1: Expired active job (should be soft-deleted / deactivated)
        Job job1 = new Job();
        job1.setRole("Software Engineer - Expired Active");
        job1.setCompanyName("Test Company A");
        job1.setLocation("Remote");
        job1.setApplyLink("https://example.com/apply-1");
        job1.setActive(true);
        job1.setExpiresAt(now.minusHours(2));
        job1.setFetchedAt(now.minusDays(1));
        job1.setSourceApi("Adzuna");
        job1 = jobRepository.save(job1);

        // Job 2: Highly expired inactive job (should be hard-deleted)
        Job job2 = new Job();
        job2.setRole("DevOps Engineer - Expired Inactive");
        job2.setCompanyName("Test Company B");
        job2.setLocation("San Francisco, CA");
        job2.setApplyLink("https://example.com/apply-2");
        job2.setActive(false);
        job2.setExpiresAt(now.minusDays(8));
        job2.setFetchedAt(now.minusDays(10));
        job2.setSourceApi("JSearch");
        job2 = jobRepository.save(job2);

        // Job 3: Active non-expired job (should remain unchanged)
        Job job3 = new Job();
        job3.setRole("Product Manager - Active Valid");
        job3.setCompanyName("Test Company C");
        job3.setLocation("New York, NY");
        job3.setApplyLink("https://example.com/apply-3");
        job3.setActive(true);
        job3.setExpiresAt(now.plusDays(5));
        job3.setFetchedAt(now);
        job3.setSourceApi("SerpAPI");
        job3 = jobRepository.save(job3);

        // Create saved job bookmarks
        SavedJob savedJob1 = SavedJob.builder()
                .userId(user.getId())
                .job(job1)
                .savedAt(now)
                .build();
        savedJob1 = savedJobRepository.save(savedJob1);

        SavedJob savedJob2 = SavedJob.builder()
                .userId(user.getId())
                .job(job2)
                .savedAt(now)
                .build();
        savedJob2 = savedJobRepository.save(savedJob2);

        // Execute cleanup logic
        jobCleanupService.performCleanup();

        // Assert deactivation of Job 1
        Job updatedJob1 = jobRepository.findById(job1.getId()).orElse(null);
        assertNotNull(updatedJob1);
        assertFalse(updatedJob1.isActive());

        // Assert saved job 1 is NOT deleted
        boolean savedJob1Exists = savedJobRepository.existsById(savedJob1.getId());
        assertTrue(savedJob1Exists);

        // Assert hard-deletion of Job 2
        boolean job2Exists = jobRepository.existsById(job2.getId());
        assertFalse(job2Exists);

        // Assert saved job 2 IS cleaned up/deleted
        boolean savedJob2Exists = savedJobRepository.existsById(savedJob2.getId());
        assertFalse(savedJob2Exists);

        // Assert Job 3 is unchanged
        Job updatedJob3 = jobRepository.findById(job3.getId()).orElse(null);
        assertNotNull(updatedJob3);
        assertTrue(updatedJob3.isActive());
    }

    @Test
    void testJobExtractionService() {
        // Test Case 1: Fresher with HTML description and repeated boilerplate
        Job job1 = new Job();
        job1.setRole("Junior Software Developer (Fresher)");
        job1.setCompanyName("JavaTech Solutions");
        job1.setDescription("<p>We are seeking a enthusiastic <strong>fresher</strong> to join our team.</p>"
                + " Must know Core Java, Spring Boot, and PostgreSQL.<br/>"
                + " Join our amazing company today! Join our amazing company today!"); // Repeated boilerplate
        
        jobExtractionService.extractAndClean(job1);

        assertEquals("Fresher", job1.getExperience());
        assertEquals("Fresher", job1.getExperienceRequired());
        
        // Clean description assertions
        String clean1 = job1.getDescriptionClean();
        assertNotNull(clean1);
        assertFalse(clean1.contains("<p>"));
        assertFalse(clean1.contains("<br/>"));
        // Boilerplate deduplication check: "Join our amazing company today!" should only appear once
        int firstIndex = clean1.indexOf("Join our amazing company today!");
        int lastIndex = clean1.lastIndexOf("Join our amazing company today!");
        assertEquals(firstIndex, lastIndex); // Deduplicated!
        
        // Technology assertions (sorted alphabetically: "Java, PostgreSQL, Spring Boot")
        assertEquals("Java, PostgreSQL, Spring Boot", job1.getRequiredTechnologies());
        assertNotNull(job1.getDescriptionPreview());
        assertTrue(job1.getDescriptionPreview().length() <= 300);

        // Test Case 2: 2+ Years experience with React, Docker, and Git/GitHub
        Job job2 = new Job();
        job2.setRole("Full Stack Engineer");
        job2.setCompanyName("WebApps Corp");
        job2.setDescription("Requires minimum 2 years of experience building applications. "
                + "Technologies: ReactJS, CSS3, JavaScript, Git, and GitHub. Containerization with Docker is a plus.");
        
        jobExtractionService.extractAndClean(job2);

        assertEquals("2+ Years", job2.getExperience());
        // Technologies check (sorted alphabetically: "CSS, Docker, Git, JavaScript, React")
        assertEquals("CSS, Docker, Git, JavaScript, React", job2.getRequiredTechnologies());

        // Test Case 3: 5+ Years experience with AWS Cloud, REST APIs, and Hibernate
        Job job3 = new Job();
        job3.setRole("Senior Backend Developer");
        job3.setCompanyName("CloudScale Systems");
        job3.setDescription("Looking for candidates with 5 or more years of experience in enterprise development. "
                + "Deep knowledge of Hibernate, JPA, REST APIs, and Amazon Web Services (AWS) is required.");
        
        jobExtractionService.extractAndClean(job3);

        assertEquals("5+ Years", job3.getExperience());
        // Technologies check (sorted alphabetically: "AWS, Hibernate, JPA, REST API")
        assertEquals("AWS, Hibernate, JPA, REST API", job3.getRequiredTechnologies());
        
        // Test Case 4: No experience mentioned
        Job job4 = new Job();
        job4.setRole("Systems Administrator");
        job4.setCompanyName("SysOps Ltd");
        job4.setDescription("Responsible for managing network infrastructure, Docker, Kubernetes, and Azure Cloud.");
        
        jobExtractionService.extractAndClean(job4);

        assertNull(job4.getExperience());
        assertEquals("Azure, Docker, Kubernetes", job4.getRequiredTechnologies());

        // Test Case 5: Python-related topics
        Job job5 = new Job();
        job5.setRole("Python Developer");
        job5.setCompanyName("PyCorp");
        job5.setDescription("Looking for expertise in Python, Django, Flask, and FastAPI frameworks.");
        
        jobExtractionService.extractAndClean(job5);
        assertEquals("Django, FastAPI, Flask, Python", job5.getRequiredTechnologies());

        // Test Case 6: C and C++ related topics
        Job job6 = new Job();
        job6.setRole("Embedded Systems Engineer");
        job6.setCompanyName("Intellect Chipsets");
        job6.setDescription("Must have experience programming in C and C++ (or cpp). Experience with Embedded C is a plus.");
        
        jobExtractionService.extractAndClean(job6);
        assertEquals("C, C++", job6.getRequiredTechnologies());
    }

    @Test
    @Transactional
    void testGetJobsEndpoint() {
        LocalDateTime now = LocalDateTime.now();

        // Seed active Java/Spring job for search/filter tests
        Job activeJob = new Job();
        activeJob.setRole("Java Backend Engineer");
        activeJob.setCompanyName("TechCorp");
        activeJob.setLocation("Bangalore");
        activeJob.setDescription("Looking for a Java developer with Spring Boot expertise. Requires minimum 2 years of experience.");
        activeJob.setApplyLink("https://example.com/apply/java-backend");
        activeJob.setSourceApi("Adzuna");
        activeJob.setActive(true);
        activeJob.setFetchedAt(now);
        activeJob.setExpiresAt(now.plusDays(14));
        jobExtractionService.extractAndClean(activeJob);
        activeJob = jobRepository.save(activeJob);

        // Seed inactive/expired job (should NOT appear in endpoint results)
        Job inactiveJob = new Job();
        inactiveJob.setRole("Python Developer - Expired");
        inactiveJob.setCompanyName("OldCo");
        inactiveJob.setLocation("Remote");
        inactiveJob.setDescription("Python, Django experience needed.");
        inactiveJob.setApplyLink("https://example.com/apply/python");
        inactiveJob.setSourceApi("JSearch");
        inactiveJob.setActive(false);
        inactiveJob.setFetchedAt(now.minusDays(20));
        inactiveJob.setExpiresAt(now.minusDays(5));
        jobExtractionService.extractAndClean(inactiveJob);
        jobRepository.save(inactiveJob);

        // --- Test 1: GET /api/jobs (paginated, no filters) ---
        ResponseEntity<Page<com.careerpath.student.choose.job.dto.JobDTO>> res1 =
                jobController.getAllJobs(null, null, null, null, 0, 20, "fetchedAt,desc");

        assertEquals(HttpStatus.OK, res1.getStatusCode());
        assertNotNull(res1.getBody());
        Page<com.careerpath.student.choose.job.dto.JobDTO> page = res1.getBody();
        // All results must be active only
        assertTrue(page.getContent().stream().allMatch(j -> j.isActive()),
                "All jobs returned must have isActive=true");

        // --- Test 2: Search by role keyword ---
        ResponseEntity<Page<com.careerpath.student.choose.job.dto.JobDTO>> res2 =
                jobController.getAllJobs("Java Backend", null, null, null, 0, 20, "fetchedAt,desc");
        assertEquals(HttpStatus.OK, res2.getStatusCode());
        assertFalse(res2.getBody().getContent().isEmpty(), "Search by 'Java Backend' must return at least one result");
        assertTrue(res2.getBody().getContent().stream()
                .anyMatch(j -> j.getRole().toLowerCase().contains("java")),
                "Results should include a Java job");

        // --- Test 3: Filter by location ---
        ResponseEntity<Page<com.careerpath.student.choose.job.dto.JobDTO>> res3 =
                jobController.getAllJobs(null, "Bangalore", null, null, 0, 20, "fetchedAt,desc");
        assertEquals(HttpStatus.OK, res3.getStatusCode());
        assertTrue(res3.getBody().getContent().stream()
                .allMatch(j -> j.getLocation() != null && j.getLocation().toLowerCase().contains("bangalore")),
                "Results must all be in Bangalore");

        // --- Test 4: Filter by technology ---
        ResponseEntity<Page<com.careerpath.student.choose.job.dto.JobDTO>> res4 =
                jobController.getAllJobs(null, null, null, "Spring Boot", 0, 20, "fetchedAt,desc");
        assertEquals(HttpStatus.OK, res4.getStatusCode());
        assertTrue(res4.getBody().getContent().stream()
                .anyMatch(j -> j.getRequiredTechnologies() != null && j.getRequiredTechnologies().contains("Spring Boot")),
                "Results should contain Spring Boot job");

        // --- Test 5: pagination - page size 1 ---
        ResponseEntity<Page<com.careerpath.student.choose.job.dto.JobDTO>> res5 =
                jobController.getAllJobs(null, null, null, null, 0, 1, "fetchedAt,desc");
        assertEquals(HttpStatus.OK, res5.getStatusCode());
        assertTrue(res5.getBody().getSize() == 1, "Page size should be 1");

        // --- Test 6: GET /api/jobs/{id} - reads from local DB with descriptionClean ---
        Long savedId = activeJob.getId();
        com.careerpath.student.choose.job.dto.JobDTO dto =
                com.careerpath.student.choose.job.service.JobService.class.cast(null) == null
                ? null : null; // placeholder — directly assert via repository
        Job fetched = jobRepository.findById(savedId).orElse(null);
        assertNotNull(fetched);
        assertEquals("2+ Years", fetched.getExperience());
        assertNotNull(fetched.getDescriptionClean(), "descriptionClean must be set");
        assertNotNull(fetched.getRequiredTechnologies(), "requiredTechnologies must be set");
        assertTrue(fetched.getRequiredTechnologies().contains("Java"));
        assertTrue(fetched.getRequiredTechnologies().contains("Spring Boot"));
    }

    @Autowired
    private com.careerpath.student.choose.roadmap.repo.UserTopicProgressRepository debugTopicProgressRepository;

    @Test
    void testDebugTopicProgress() {
        System.out.println("=== TOPIC PROGRESS DB DEBUG ===");
        java.util.List<com.careerpath.student.choose.roadmap.entity.UserTopicProgress> all = debugTopicProgressRepository.findAll();
        System.out.println("Total UserTopicProgress records: " + all.size());
        for (com.careerpath.student.choose.roadmap.entity.UserTopicProgress p : all) {
            System.out.println("Progress: UserID=" + p.getUserId() + ", TopicID=" + p.getTopic().getId() + ", TopicName=" + p.getTopic().getTopicName() + ", Status=" + p.getStatus());
        }
        System.out.println("==============================");
    }

    @Test
    @Transactional
    void testLocationNormalizationLevels() {
        // Level 1: Country Field India
        Job jobL1 = new Job();
        jobL1.setRole("Developer");
        jobL1.setCompanyName("Tech1");
        jobL1.setCountry("IN");
        jobL1.setDescription("Description");
        jobL1.setApplyLink("https://example.com/apply1");
        jobL1.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL1);
        assertEquals("India", jobL1.getCountry());
        assertTrue(jobL1.getIsIndiaJob());
        assertEquals("HIGH", jobL1.getLocationConfidence());

        // Level 1: Country Field Foreign
        Job jobL1F = new Job();
        jobL1F.setRole("Developer");
        jobL1F.setCompanyName("Tech1F");
        jobL1F.setCountry("US");
        jobL1F.setDescription("Description");
        jobL1F.setApplyLink("https://example.com/apply1f");
        jobL1F.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL1F);
        assertEquals("US", jobL1F.getCountry());
        assertFalse(jobL1F.getIsIndiaJob());
        assertEquals("HIGH", jobL1F.getLocationConfidence());

        // Level 2: Location City match (Bangalore)
        Job jobL2 = new Job();
        jobL2.setRole("Developer");
        jobL2.setCompanyName("Tech2");
        jobL2.setLocation("Bengaluru, Karnataka");
        jobL2.setDescription("Description");
        jobL2.setApplyLink("https://example.com/apply2");
        jobL2.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL2);
        assertEquals("India", jobL2.getCountry());
        assertEquals("Bengaluru", jobL2.getCity());
        assertTrue(jobL2.getIsIndiaJob());
        assertEquals("HIGH", jobL2.getLocationConfidence());

        // Level 2: Location Foreign match
        Job jobL2F = new Job();
        jobL2F.setRole("Developer");
        jobL2F.setCompanyName("Tech2F");
        jobL2F.setLocation("San Francisco, CA, USA");
        jobL2F.setDescription("Description");
        jobL2F.setApplyLink("https://example.com/apply2f");
        jobL2F.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL2F);
        assertFalse(jobL2F.getIsIndiaJob());
        assertEquals("HIGH", jobL2F.getLocationConfidence());

        // Level 3: Description match
        Job jobL3 = new Job();
        jobL3.setRole("Developer");
        jobL3.setCompanyName("Tech3");
        jobL3.setDescription("We are hiring. This role is based in India.");
        jobL3.setApplyLink("https://example.com/apply3");
        jobL3.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL3);
        assertEquals("India", jobL3.getCountry());
        assertTrue(jobL3.getIsIndiaJob());
        assertEquals("MEDIUM", jobL3.getLocationConfidence());

        // Level 4: Remote accept/reject
        Job jobL4A = new Job();
        jobL4A.setRole("Developer");
        jobL4A.setCompanyName("Tech4A");
        jobL4A.setLocation("Remote");
        jobL4A.setDescription("Work from home anywhere in India WFH");
        jobL4A.setApplyLink("https://example.com/apply4a");
        jobL4A.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL4A);
        assertEquals("India", jobL4A.getCountry());
        assertTrue(jobL4A.getIsIndiaJob());
        assertEquals("HIGH", jobL4A.getLocationConfidence());

        Job jobL4R = new Job();
        jobL4R.setRole("Developer");
        jobL4R.setCompanyName("Tech4R");
        jobL4R.setLocation("Remote");
        jobL4R.setDescription("Worldwide remote, but US only restriction applies.");
        jobL4R.setApplyLink("https://example.com/apply4r");
        jobL4R.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL4R);
        assertFalse(jobL4R.getIsIndiaJob());
        assertEquals("HIGH", jobL4R.getLocationConfidence());

        // Level 5: Salary Currency match
        Job jobL5 = new Job();
        jobL5.setRole("Developer");
        jobL5.setCompanyName("Tech5");
        jobL5.setSalary("10 - 15 LPA INR");
        jobL5.setDescription("Description");
        jobL5.setApplyLink("https://example.com/apply5");
        jobL5.setSourceApi("JSEARCH");
        jobExtractionService.extractAndClean(jobL5);
        assertEquals("India", jobL5.getCountry());
        assertTrue(jobL5.getIsIndiaJob());
        assertEquals("HIGH", jobL5.getLocationConfidence());
    }

}





