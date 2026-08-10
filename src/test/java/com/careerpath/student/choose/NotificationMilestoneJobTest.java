package com.careerpath.student.choose;

import static org.junit.jupiter.api.Assertions.*;

import com.careerpath.student.choose.job.controller.JobController;
import com.careerpath.student.choose.job.dto.CreateJobRequest;
import com.careerpath.student.choose.job.dto.JobDTO;
import com.careerpath.student.choose.notification.NotificationController;
import com.careerpath.student.choose.notification.Notification;
import com.careerpath.student.choose.notification.NotificationRepository;
import com.careerpath.student.choose.notification.NotificationType;
import com.careerpath.student.choose.roadmap.entity.CareerTrack;
import com.careerpath.student.choose.roadmap.entity.RoadmapStatus;
import com.careerpath.student.choose.roadmap.entity.UserRoadmapProgress;
import com.careerpath.student.choose.roadmap.repo.CareerTrackRepository;
import com.careerpath.student.choose.roadmap.repo.UserRoadmapProgressRepository;
import com.careerpath.student.choose.user.AuthProvider;
import com.careerpath.student.choose.user.Role;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class NotificationMilestoneJobTest {

    @Autowired
    private JobController jobController;

    @Autowired
    private NotificationController notificationController;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CareerTrackRepository careerTrackRepository;

    @Autowired
    private UserRoadmapProgressRepository roadmapProgressRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        // Alter type column to be VARCHAR to support the new enum value NEW_JOB_POSTED in MySQL
        jdbcTemplate.execute("ALTER TABLE notifications MODIFY type VARCHAR(255) NULL;");
    }

    private User createAndAuthenticateUser() {
        String email = "notif_user_" + UUID.randomUUID() + "@gmail.com";
        User user = User.builder()
                .name("Notif Test User")
                .email(email)
                .password("password123")
                .provider(AuthProvider.LOCAL)
                .role(Role.student)
                .createdAt(LocalDateTime.now())
                .build();
        user = userRepository.save(user);

        // Authenticate the user in SecurityContext
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, "password123")
        );

        return user;
    }

    @Test
    @SuppressWarnings("unchecked")
    void testNewJobMatchingCareerTrackTriggersNotificationAndDeletion() {
        User user = createAndAuthenticateUser();

        // Find standard Java Full Stack and Flutter Developer tracks
        CareerTrack javaTrack = careerTrackRepository.findByName("Java Full Stack").orElseThrow();
        CareerTrack flutterTrack = careerTrackRepository.findByName("Flutter Developer").orElseThrow();

        // Enroll user in Java Full Stack
        UserRoadmapProgress progress = UserRoadmapProgress.builder()
                .userId(user.getId())
                .careerTrack(javaTrack)
                .overallProgressPercent(10.0)
                .status(RoadmapStatus.ACTIVE)
                .build();
        roadmapProgressRepository.save(progress);

        // 1. Post a job that matches Java Full Stack
        CreateJobRequest matchingJobRequest = CreateJobRequest.builder()
                .companyName("FinTech Solutions Ltd")
                .role("Senior Java Full Stack Engineer")
                .location("Bangalore, India")
                .description("We need a senior Spring Boot + React developer.")
                .salary("$110,000")
                .applyLink("https://fintech.jobs/apply-java-" + UUID.randomUUID())
                .source("Indeed")
                .jobType("Full-time")
                .requiredSkills("Java, Spring Boot, React")
                .build();

        ResponseEntity<?> response = jobController.createJob(matchingJobRequest);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        JobDTO matchedJob = (JobDTO) response.getBody();
        assertNotNull(matchedJob);

        // Verify notification is triggered
        List<Notification> userNotifs = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        assertEquals(1, userNotifs.size());
        Notification notification = userNotifs.get(0);
        assertEquals("New Job Matching Your Career Track! 💼", notification.getTitle());
        assertTrue(notification.getMessage().contains("FinTech Solutions Ltd"));
        assertTrue(notification.getMessage().contains("Senior Java Full Stack Engineer"));
        assertEquals(NotificationType.NEW_JOB_POSTED, notification.getType());

        // 2. Post a job that matches Flutter Developer (does not match user's Java Full Stack track)
        CreateJobRequest nonMatchingJobRequest = CreateJobRequest.builder()
                .companyName("AppCraft Studio")
                .role("Flutter App Developer")
                .location("Remote")
                .description("Build cross-platform applications using Flutter and Dart.")
                .salary("$95,000")
                .applyLink("https://appcraft.jobs/apply-flutter-" + UUID.randomUUID())
                .source("LinkedIn")
                .jobType("Full-time")
                .requiredSkills("Flutter, Dart")
                .build();

        ResponseEntity<?> response2 = jobController.createJob(nonMatchingJobRequest);
        assertEquals(HttpStatus.CREATED, response2.getStatusCode());

        // Verify user did NOT receive a new notification (size remains 1)
        List<Notification> userNotifsAfter = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        assertEquals(1, userNotifsAfter.size());

        // 3. Verify DELETE /api/notifications/all removes all notifications
        ResponseEntity<?> deleteResponse = notificationController.deleteAllNotifications();
        assertEquals(HttpStatus.OK, deleteResponse.getStatusCode());
        Map<String, String> deleteBody = (Map<String, String>) deleteResponse.getBody();
        assertNotNull(deleteBody);
        assertEquals("All notifications deleted successfully", deleteBody.get("message"));

        // Verify database is cleared
        List<Notification> userNotifsCleared = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        assertEquals(0, userNotifsCleared.size());
    }
}
