package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.*;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    @Mock
    private UserRoadmapProgressRepository roadmapProgressRepository;
    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;
    @Mock
    private RoadmapProjectRepository projectRepository;
    @Mock
    private DsaProgressRepository dsaProgressRepository;
    @Mock
    private CareerReadinessService careerReadinessService;
    @Mock
    private SkillRepository skillRepository;
    @Mock
    private UserSkillRepository userSkillRepository;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    private Integer userId = 1;

    @Test
    void testGetDashboard_ActiveRoadmapAndWiredWidgets() throws Exception {
        // Mock active career track and roadmap progress
        CareerTrack track = CareerTrack.builder().id(1L).name("Java Full Stack").build();
        UserRoadmapProgress urp = UserRoadmapProgress.builder()
                .userId(userId)
                .careerTrack(track)
                .overallProgressPercent(25.0)
                .status(RoadmapStatus.ACTIVE)
                .build();
        when(roadmapProgressRepository.findByUserId(userId)).thenReturn(Collections.singletonList(urp));

        // Mock Skills count (Phase 3 spec: wired to UserSkill completed rows)
        Skill s1 = new Skill(10L, "Java Basics", "Java Full Stack");
        Skill s2 = new Skill(11L, "OOP Principles", "Java Full Stack");
        when(skillRepository.findAllByCareerTrackId(1L)).thenReturn(Arrays.asList(s1, s2));

        UserSkill us1 = new UserSkill(1L, 1L, 10L, "COMPLETED");
        UserSkill us2 = new UserSkill(2L, 1L, 11L, "IN_PROGRESS");
        when(userSkillRepository.findByUserId(1L)).thenReturn(Arrays.asList(us1, us2));

        // Mock topics count
        when(topicRepository.countByCareerTrackId(1L)).thenReturn(2L);

        // Mock Projects count
        when(projectRepository.countByCareerTrackId(1L)).thenReturn(1L);

        // Mock Next Unlocked Topic
        RoadmapStage stage = RoadmapStage.builder().careerTrack(track).build();
        RoadmapTopic topic = RoadmapTopic.builder().id(101L).topicName("Java Basics").stage(stage).build();
        UserTopicProgress utp = UserTopicProgress.builder().topic(topic).status(TopicStatus.UNLOCKED).build();
        when(topicProgressRepository.findByUserIdAndStatus(userId, TopicStatus.UNLOCKED))
                .thenReturn(Collections.singletonList(utp));

        // Mock completed projects computation
        RoadmapProject proj = RoadmapProject.builder().id(1L).requiredTopics(Collections.singletonList(topic)).build();
        when(projectRepository.findByCareerTrackId(1L)).thenReturn(Collections.singletonList(proj));
        when(topicProgressRepository.findByUserIdAndTopicId(userId, 101L))
                .thenReturn(Optional.of(UserTopicProgress.builder().status(TopicStatus.COMPLETED).build()));



        // Mock DSA tracker module
        DsaProgress dsa = DsaProgress.builder().userId(1L).easyCount(10).mediumCount(5).hardCount(2).streak(7).build();
        when(dsaProgressRepository.findByUserId(1L)).thenReturn(Optional.of(dsa));

        // Mock Placement/Readiness Score
        CareerReadinessDTO readiness = CareerReadinessDTO.builder()
                .totalScore(85.0)
                .readinessLevel("EXCEPTIONAL")
                .improvementSuggestions(Arrays.asList("Good job!"))
                .build();
        when(careerReadinessService.getScore(userId)).thenReturn(readiness);

        DashboardDTO result = dashboardService.getDashboard(userId);

        assertNotNull(result);
        assertEquals("Java Full Stack", result.getCurrentCareerTrack());
        assertEquals(1L, result.getCareerTrackId());
        assertEquals(25.0, result.getProgressPercent());

        // Skills Learned Count: Only 1 (us1) out of the two track skills is "COMPLETED"
        assertEquals(1L, result.getTopicsCompleted());
        assertEquals(2L, result.getTotalTopics());

        // Projects Built: 1 completed
        assertEquals(1L, result.getProjectsCompleted());
        assertEquals(1L, result.getTotalProjects());

        // DSA
        assertEquals(10, result.getDsaEasyCount());
        assertEquals(5, result.getDsaMediumCount());
        assertEquals(2, result.getDsaHardCount());
        assertEquals(17, result.getDsaTotal());
        assertEquals(7, result.getDsaStreak());

        // Career Readiness
        assertEquals(85.0, result.getCareerReadinessScore());
        assertEquals("EXCEPTIONAL", result.getReadinessLevel());
        assertEquals(1, result.getImprovementSuggestions().size());
    }
}
