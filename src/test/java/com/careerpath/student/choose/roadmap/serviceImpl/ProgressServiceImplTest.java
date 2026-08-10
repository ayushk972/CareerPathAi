package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProgressServiceImplTest {

    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private UserRoadmapProgressRepository roadmapProgressRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;
    @Mock
    private RoadmapStageRepository stageRepository;
    @Mock
    private TopicDependencyRepository dependencyRepository;
    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private CareerTrackServiceImpl careerTrackService;

    @InjectMocks
    private ProgressServiceImpl progressService;

    private Integer userId = 1;
    private Long trackId = 2L;

    @Test
    void testGetCurrentPosition_NoLastVisitedTopic() {
        CareerTrack track = CareerTrack.builder().id(trackId).build();
        UserRoadmapProgress urp = UserRoadmapProgress.builder()
            .userId(userId)
            .careerTrack(track)
            .lastVisitedTopic(null)
            .build();

        when(roadmapProgressRepository.findByUserIdAndCareerTrackId(userId, trackId))
            .thenReturn(Optional.of(urp));

        CurrentPositionDTO result = progressService.getCurrentPosition(userId, trackId);

        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(trackId, result.getCareerTrackId());
        assertNull(result.getTopicId());
        assertNull(result.getStageId());
    }

    @Test
    void testGetCurrentPosition_WithLastVisitedTopic() {
        CareerTrack track = CareerTrack.builder().id(trackId).build();
        RoadmapStage stage = RoadmapStage.builder().id(10L).careerTrack(track).build();
        RoadmapTopic topic = RoadmapTopic.builder().id(101L).stage(stage).build();

        UserRoadmapProgress urp = UserRoadmapProgress.builder()
            .userId(userId)
            .careerTrack(track)
            .lastVisitedTopic(topic)
            .build();

        when(roadmapProgressRepository.findByUserIdAndCareerTrackId(userId, trackId))
            .thenReturn(Optional.of(urp));

        CurrentPositionDTO result = progressService.getCurrentPosition(userId, trackId);

        assertNotNull(result);
        assertEquals(userId, result.getUserId());
        assertEquals(trackId, result.getCareerTrackId());
        assertEquals(101L, result.getTopicId());
        assertEquals(10L, result.getStageId());
    }

    @Test
    void testUpdateCurrentPosition_Success() {
        CareerTrack track = CareerTrack.builder().id(trackId).build();
        RoadmapStage stage = RoadmapStage.builder().id(10L).careerTrack(track).build();
        RoadmapTopic topic = RoadmapTopic.builder().id(101L).stage(stage).build();

        UserRoadmapProgress urp = UserRoadmapProgress.builder()
            .userId(userId)
            .careerTrack(track)
            .build();

        when(roadmapProgressRepository.findByUserIdAndCareerTrackId(userId, trackId))
            .thenReturn(Optional.of(urp));
        when(topicRepository.findById(101L)).thenReturn(Optional.of(topic));

        progressService.updateCurrentPosition(userId, trackId, 101L);

        assertEquals(topic, urp.getLastVisitedTopic());
        verify(roadmapProgressRepository, times(1)).save(urp);
    }

    @Test
    void testUpdateCurrentPosition_WrongTrack() {
        CareerTrack track = CareerTrack.builder().id(trackId).build();
        CareerTrack otherTrack = CareerTrack.builder().id(99L).build();
        RoadmapStage stage = RoadmapStage.builder().id(10L).careerTrack(otherTrack).build();
        RoadmapTopic topic = RoadmapTopic.builder().id(101L).stage(stage).build();

        UserRoadmapProgress urp = UserRoadmapProgress.builder()
            .userId(userId)
            .careerTrack(track)
            .build();

        when(roadmapProgressRepository.findByUserIdAndCareerTrackId(userId, trackId))
            .thenReturn(Optional.of(urp));
        when(topicRepository.findById(101L)).thenReturn(Optional.of(topic));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            progressService.updateCurrentPosition(userId, trackId, 101L);
        });

        assertEquals("Topic does not belong to the requested career track", exception.getMessage());
        verify(roadmapProgressRepository, never()).save(any());
    }
}
