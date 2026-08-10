package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RoadmapEnrollmentServiceImplTest {

    @Mock
    private UserRoadmapProgressRepository progressRepository;
    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private CareerTrackRepository trackRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;
    @Mock
    private TopicDependencyRepository dependencyRepository;
    @Mock
    private CareerTrackServiceImpl careerTrackService;
    @Mock
    private UserSkillRepository userSkillRepository;
    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private RoadmapEnrollmentServiceImpl enrollmentService;

    private Integer userId = 1;

    @Test
    void testEnrollUser_FirstYearNoSkills() {
        Long trackId = 1L;
        EnrollRoadmapRequest request = EnrollRoadmapRequest.builder()
            .careerTrackId(trackId)
            .collegeYear(1)
            .dailyStudyHours(2)
            .build();

        when(progressRepository.existsByUserIdAndCareerTrackId(userId, trackId)).thenReturn(false);
        CareerTrack track = CareerTrack.builder().id(trackId).name("Java Full Stack").build();
        when(trackRepository.findById(trackId)).thenReturn(Optional.of(track));

        RoadmapStage stage = RoadmapStage.builder().id(10L).stageName("Foundation").stageOrder(1).build();
        RoadmapTopic t1 = RoadmapTopic.builder().id(101L).topicName("Java Basics").stage(stage).estimatedHours(10).difficulty(Difficulty.BEGINNER).build();
        when(topicRepository.findAllByCareerTrackId(trackId)).thenReturn(Collections.singletonList(t1));

        when(skillRepository.findAll()).thenReturn(Collections.emptyList());
        when(userSkillRepository.findByUserId(userId.longValue())).thenReturn(Collections.emptyList());

        when(dependencyRepository.findByTopicId(101L)).thenReturn(Collections.emptyList());

        UserRoadmapProgress urpMock = UserRoadmapProgress.builder()
            .id(500L)
            .userId(userId)
            .careerTrack(track)
            .overallProgressPercent(0.0)
            .dailyStudyHours(2)
            .status(RoadmapStatus.ACTIVE)
            .build();
        when(progressRepository.findByUserIdAndCareerTrackId(userId, trackId)).thenReturn(Optional.of(urpMock));
        when(topicRepository.countByCareerTrackId(trackId)).thenReturn(1L);
        when(topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId)).thenReturn(0L);
        when(careerTrackService.getTrackWithProgress(trackId, userId)).thenReturn(CareerTrackDTO.builder().id(trackId).name("Java Full Stack").build());

        UserProgressDTO result = enrollmentService.enrollUser(userId, request);

        assertNotNull(result);
        assertEquals(0.0, result.getOverallProgressPercent());
        verify(topicProgressRepository, atLeastOnce()).save(argThat(utp -> utp.getStatus() == TopicStatus.UNLOCKED));
    }

    @Test
    void testEnrollUser_ThirdYearSkipsFoundationAndSpeedsUp() {
        Long trackId = 1L;
        EnrollRoadmapRequest request = EnrollRoadmapRequest.builder()
            .careerTrackId(trackId)
            .collegeYear(3)
            .dailyStudyHours(4)
            .build();

        when(progressRepository.existsByUserIdAndCareerTrackId(userId, trackId)).thenReturn(false);
        CareerTrack track = CareerTrack.builder().id(trackId).name("Java Full Stack").build();
        when(trackRepository.findById(trackId)).thenReturn(Optional.of(track));

        RoadmapStage stage = RoadmapStage.builder().id(10L).stageName("Foundation").stageOrder(1).build();
        RoadmapTopic t1 = RoadmapTopic.builder().id(101L).topicName("Java Basics").stage(stage).estimatedHours(12).difficulty(Difficulty.BEGINNER).build();
        when(topicRepository.findAllByCareerTrackId(trackId)).thenReturn(Collections.singletonList(t1));

        when(skillRepository.findAll()).thenReturn(Collections.emptyList());
        when(userSkillRepository.findByUserId(userId.longValue())).thenReturn(Collections.emptyList());

        UserRoadmapProgress urpMock = UserRoadmapProgress.builder()
            .id(500L)
            .userId(userId)
            .careerTrack(track)
            .overallProgressPercent(100.0)
            .dailyStudyHours(4)
            .status(RoadmapStatus.COMPLETED)
            .build();
        when(progressRepository.findByUserIdAndCareerTrackId(userId, trackId)).thenReturn(Optional.of(urpMock));
        when(topicRepository.countByCareerTrackId(trackId)).thenReturn(1L);
        when(topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId)).thenReturn(1L);
        when(careerTrackService.getTrackWithProgress(trackId, userId)).thenReturn(CareerTrackDTO.builder().id(trackId).name("Java Full Stack").build());

        UserProgressDTO result = enrollmentService.enrollUser(userId, request);

        assertNotNull(result);
        assertEquals(100.0, result.getOverallProgressPercent());
        verify(topicProgressRepository).save(argThat(utp -> utp.getStatus() == TopicStatus.COMPLETED));
    }
}
