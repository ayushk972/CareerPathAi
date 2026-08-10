package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.CareerReadinessService;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AiMentorRoadmapServiceImplTest {

    @Mock
    private UserRoadmapProgressRepository progressRepository;
    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;
    @Mock
    private RoadmapStageRepository stageRepository;
    @Mock
    private CareerReadinessService careerReadinessService;

    @InjectMocks
    private AiMentorRoadmapServiceImpl aiMentorService;

    private final Integer userId = 1;

    @Test
    void testGetAiMentorContext_Success() {
        Long trackId = 1L;

        CareerTrack track = CareerTrack.builder()
            .id(trackId)
            .name("Java Full Stack")
            .build();

        UserRoadmapProgress urp = UserRoadmapProgress.builder()
            .userId(userId)
            .careerTrack(track)
            .overallProgressPercent(25.5)
            .status(RoadmapStatus.ACTIVE)
            .build();

        when(progressRepository.findByUserIdAndCareerTrackId(userId, trackId)).thenReturn(Optional.of(urp));

        RoadmapStage s1 = RoadmapStage.builder().id(10L).stageName("Foundation").stageOrder(1).build();
        RoadmapStage s2 = RoadmapStage.builder().id(11L).stageName("Core Skills").stageOrder(2).build();
        when(stageRepository.findByCareerTrackIdOrderByStageOrderAsc(trackId)).thenReturn(Arrays.asList(s1, s2));

        // Mock topic count and completed progress to determine current stage
        when(topicRepository.countByStageId(10L)).thenReturn(2L);
        when(topicProgressRepository.countCompletedByUserIdAndStageId(userId, 10L)).thenReturn(2L); // completed s1

        when(topicRepository.countByStageId(11L)).thenReturn(3L);
        when(topicProgressRepository.countCompletedByUserIdAndStageId(userId, 11L)).thenReturn(1L); // incomplete s2

        // Mock locked topic
        RoadmapTopic t1 = RoadmapTopic.builder().id(101L).topicName("Spring Boot").stage(s2).build();
        UserTopicProgress utp = UserTopicProgress.builder()
            .topic(t1)
            .status(TopicStatus.LOCKED)
            .build();
        when(topicProgressRepository.findByUserIdAndTrackId(userId, trackId)).thenReturn(Collections.singletonList(utp));

        // Mock career readiness score
        CareerReadinessDTO readiness = CareerReadinessDTO.builder().totalScore(65.0).build();
        when(careerReadinessService.getScore(userId)).thenReturn(readiness);

        // Mock total topics
        when(topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId)).thenReturn(3L);
        when(topicRepository.countByCareerTrackId(trackId)).thenReturn(5L);

        AiMentorContextPayloadDTO payload = aiMentorService.getAiMentorContext(userId, trackId);

        assertNotNull(payload);
        assertEquals(userId, payload.getUserId());
        assertEquals(trackId, payload.getCareerTrackId());
        assertEquals("Java Full Stack", payload.getCareerTrackName());
        assertEquals("Core Skills", payload.getCurrentStageName()); // incomplete stage
        assertEquals(25.5, payload.getOverallProgressPercent());
        assertEquals("Spring Boot", payload.getNextLockedTopicName());
        assertEquals(65.0, payload.getCareerReadinessScore());
        assertEquals(3L, payload.getCompletedTopicsCount());
        assertEquals(5L, payload.getTotalTopicsCount());
    }

    @Test
    void testGetAiMentorContext_NoActiveTrack() {
        when(progressRepository.findByUserId(userId)).thenReturn(Collections.emptyList());

        assertThrows(RuntimeException.class, () -> aiMentorService.getAiMentorContext(userId, null));
    }
}
