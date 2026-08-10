package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.resume.entity.Resume;
import com.careerpath.student.choose.resume.repository.ResumeRepository;
import com.careerpath.student.choose.roadmap.dto.CareerReadinessDTO;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CareerReadinessServiceImplTest {

    @Mock
    private CareerReadinessScoreRepository scoreRepository;
    @Mock
    private UserSkillRepository userSkillRepository;
    @Mock
    private DsaProgressRepository dsaProgressRepository;
    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private UserRoadmapProgressRepository roadmapProgressRepository;
    @Mock
    private RoadmapProjectRepository projectRepository;
    @Mock
    private ResumeRepository resumeRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;
    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private CareerReadinessServiceImpl careerReadinessService;

    private Integer userId = 1;

    @Test
    void testCalculateScore_NoActiveRoadmapsFallback() {
        when(roadmapProgressRepository.findByUserId(userId)).thenReturn(Collections.emptyList());
        
        UserSkill skill1 = new UserSkill(1L, 1L, 10L, "COMPLETED");
        UserSkill skill2 = new UserSkill(2L, 1L, 11L, "IN_PROGRESS");
        when(userSkillRepository.findByUserId(1L)).thenReturn(Arrays.asList(skill1, skill2));
        
        when(dsaProgressRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(resumeRepository.findTopByUserIdOrderByUploadedAtDesc(1L)).thenReturn(null);
        when(scoreRepository.findByUserId(userId)).thenReturn(Optional.empty());

        CareerReadinessDTO result = careerReadinessService.calculateScore(userId);

        assertNotNull(result);
        assertEquals(50.0, result.getSkillScore());
        assertEquals(0.0, result.getProjectScore());
        assertEquals(0.0, result.getDsaScore());
        assertEquals(0.0, result.getResumeScore());
        assertEquals(0.0, result.getMockInterviewScore());
        // (50 * 0.3) + 0 + 0 + 0 + 0 = 15.0
        assertEquals(15.0, result.getTotalScore());
        assertEquals("STARTER", result.getReadinessLevel());
    }

    @Test
    void testCalculateScore_WithActiveRoadmapsAndEverything() {
        CareerTrack track = CareerTrack.builder().id(1L).name("Java Full Stack").build();
        UserRoadmapProgress urp = UserRoadmapProgress.builder().userId(userId).careerTrack(track).overallProgressPercent(45.0).build();
        when(roadmapProgressRepository.findByUserId(userId)).thenReturn(Collections.singletonList(urp));

        RoadmapTopic t1 = RoadmapTopic.builder().id(101L).topicName("Java Basics").build();
        RoadmapTopic t2 = RoadmapTopic.builder().id(102L).topicName("OOPs").build();
        when(topicRepository.findAllByCareerTrackId(1L)).thenReturn(Arrays.asList(t1, t2));

        Skill s1 = new Skill(10L, "Java Basics", "Java Full Stack");
        Skill s2 = new Skill(11L, "OOPs", "Java Full Stack");
        when(skillRepository.findAll()).thenReturn(Arrays.asList(s1, s2));

        UserSkill us1 = new UserSkill(1L, 1L, 10L, "COMPLETED");
        when(userSkillRepository.findByUserId(1L)).thenReturn(Collections.singletonList(us1));

        RoadmapProject proj = RoadmapProject.builder().id(1L).title("Blog App").requiredTopics(Arrays.asList(t1, t2)).build();
        when(projectRepository.findByCareerTrackId(1L)).thenReturn(Collections.singletonList(proj));

        when(topicProgressRepository.findByUserIdAndTopicId(userId, 101L))
            .thenReturn(Optional.of(UserTopicProgress.builder().status(TopicStatus.COMPLETED).build()));
        when(topicProgressRepository.findByUserIdAndTopicId(userId, 102L))
            .thenReturn(Optional.of(UserTopicProgress.builder().status(TopicStatus.LOCKED).build()));

        DsaProgress dsa = DsaProgress.builder().userId(1L).easyCount(50).mediumCount(25).hardCount(0).build();
        when(dsaProgressRepository.findByUserId(1L)).thenReturn(Optional.of(dsa));

        Resume resume = new Resume();
        resume.setAtsScore(75);
        when(resumeRepository.findTopByUserIdOrderByUploadedAtDesc(1L)).thenReturn(resume);

        when(scoreRepository.findByUserId(userId)).thenReturn(Optional.empty());

        CareerReadinessDTO result = careerReadinessService.calculateScore(userId);

        assertNotNull(result);
        assertEquals(50.0, result.getSkillScore());
        assertEquals(50.0, result.getProjectScore());
        assertEquals(33.3, result.getDsaScore());
        assertEquals(75.0, result.getResumeScore());
        assertEquals(0.0, result.getMockInterviewScore());

        // (50 * 0.3) + (50 * 0.25) + (33.3 * 0.2) + (75 * 0.15) + 0 = 15.0 + 12.5 + 6.66 + 11.25 = 45.41 -> 45.4
        assertEquals(45.4, result.getTotalScore());
        assertEquals("DEVELOPING", result.getReadinessLevel());
    }
}
