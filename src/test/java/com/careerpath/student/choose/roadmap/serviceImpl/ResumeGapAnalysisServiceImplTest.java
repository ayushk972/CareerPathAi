package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.roadmap.dto.GapAnalysisDTO;
import com.careerpath.student.choose.roadmap.entity.CareerTrack;
import com.careerpath.student.choose.roadmap.entity.RoadmapProject;
import com.careerpath.student.choose.roadmap.entity.RoadmapTopic;
import com.careerpath.student.choose.roadmap.repo.CareerTrackRepository;
import com.careerpath.student.choose.roadmap.repo.RoadmapProjectRepository;
import com.careerpath.student.choose.roadmap.repo.RoadmapTopicRepository;
import com.careerpath.student.choose.resume.entity.Resume;
import com.careerpath.student.choose.resume.repository.ResumeRepository;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResumeGapAnalysisServiceImplTest {

    @Mock
    private CareerTrackRepository trackRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;
    @Mock
    private RoadmapProjectRepository projectRepository;
    @Mock
    private ResumeRepository resumeRepository;

    @InjectMocks
    private ResumeGapAnalysisServiceImpl gapAnalysisService;

    private Integer userId = 1;

    @Test
    void testAnalyzeGap_NoResume() {
        when(trackRepository.findById(1L)).thenReturn(Optional.of(CareerTrack.builder().id(1L).name("Java Full Stack").build()));
        
        RoadmapTopic t1 = RoadmapTopic.builder().topicName("Java Basics").build();
        RoadmapTopic t2 = RoadmapTopic.builder().topicName("Spring Boot").build();
        when(topicRepository.findAllByCareerTrackId(1L)).thenReturn(Arrays.asList(t1, t2));
        
        when(resumeRepository.findTopByUserIdOrderByUploadedAtDesc(1L)).thenReturn(null);
        when(projectRepository.findByCareerTrackId(1L)).thenReturn(Collections.emptyList());

        GapAnalysisDTO result = gapAnalysisService.analyzeGap(userId, 1L);

        assertNotNull(result);
        assertEquals(100.0, result.getGapPercentage());
        assertEquals(2, result.getMissingSkills().size());
        assertEquals("Java Full Stack", result.getCareerTrack());
    }

    @Test
    void testAnalyzeGap_WithResume() {
        when(trackRepository.findById(1L)).thenReturn(Optional.of(CareerTrack.builder().id(1L).name("Java Full Stack").build()));

        RoadmapTopic t1 = RoadmapTopic.builder().topicName("Java Basics").build();
        RoadmapTopic t2 = RoadmapTopic.builder().topicName("Spring Boot").build();
        RoadmapTopic t3 = RoadmapTopic.builder().topicName("SQL").build();
        when(topicRepository.findAllByCareerTrackId(1L)).thenReturn(Arrays.asList(t1, t2, t3));

        Resume resume = Resume.builder()
                .id(1L)
                .userId(1L)
                .fileName("resume.pdf")
                .filePath("/path")
                .atsScore(80)
                .feedback("No cert found")
                .recommendedRole("Dev")
                .missingSkills("Missing")
                .presentSkills("Java Basics")
                .build();
        when(resumeRepository.findTopByUserIdOrderByUploadedAtDesc(1L)).thenReturn(resume);

        RoadmapProject proj = RoadmapProject.builder().id(1L).title("E-Commerce Project").requiredTopics(Arrays.asList(t2, t3)).build();
        when(projectRepository.findByCareerTrackId(1L)).thenReturn(Collections.singletonList(proj));

        GapAnalysisDTO result = gapAnalysisService.analyzeGap(userId, 1L);

        assertNotNull(result);
        assertEquals(66.7, result.getGapPercentage());
        assertEquals(1, result.getUserSkills().size());
        assertEquals("Java Basics", result.getUserSkills().get(0));
        assertEquals(2, result.getMissingSkills().size());
        assertTrue(result.getMissingSkills().contains("Spring Boot"));
        assertTrue(result.getMissingSkills().contains("SQL"));
        assertEquals(1, result.getMissingProjects().size());
        assertTrue(result.getMissingProjects().get(0).startsWith("E-Commerce Project"));
    }
}
