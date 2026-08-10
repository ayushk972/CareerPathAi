package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.repository.JobRepository;
import com.careerpath.student.choose.roadmap.dto.JobMatchDTO;
import com.careerpath.student.choose.roadmap.dto.JobMatchRequest;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.RoadmapTopicRepository;
import com.careerpath.student.choose.roadmap.repo.UserRoadmapProgressRepository;
import com.careerpath.student.choose.roadmap.repo.UserTopicProgressRepository;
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
class JobMatchServiceImplTest {

    @Mock
    private UserSkillRepository userSkillRepository;
    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private UserRoadmapProgressRepository roadmapProgressRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private SkillRepository skillRepository;
    @Mock
    private RoadmapTopicRepository topicRepository;

    @InjectMocks
    private JobMatchServiceImpl jobMatchService;

    private Integer userId = 1;

    @Test
    void testMatchJob_AdHocRequest() {
        when(skillRepository.findAll()).thenReturn(Collections.emptyList());
        when(userSkillRepository.findByUserId(1L)).thenReturn(Collections.emptyList());
        when(topicProgressRepository.findByUserIdAndStatus(userId, TopicStatus.COMPLETED)).thenReturn(Collections.emptyList());

        JobMatchRequest request = JobMatchRequest.builder()
            .userId(userId)
            .jobRequiredSkills(Arrays.asList("Java", "Spring Boot", "SQL"))
            .jobTitle("Backend Dev")
            .companyName("Acme")
            .build();

        JobMatchDTO result = jobMatchService.matchJob(userId, request);

        assertNotNull(result);
        assertEquals(0.0, result.getMatchPercentage());
        assertEquals(3, result.getMissingSkills().size());
        assertEquals("POOR", result.getMatchLevel());
    }

    @Test
    void testMatchJob_WithPersistedJobAndMatchingSkills() {
        Job job = new Job(10L, "Google", "Java Dev", "Munich", "Description", "$100k", "apply", "linked", "Full", null, "Java, Python, C++");
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));

        Skill s1 = new Skill(1L, "Java", "Core");
        Skill s2 = new Skill(2L, "Python", "Data");
        when(skillRepository.findAll()).thenReturn(Arrays.asList(s1, s2));

        UserSkill us1 = new UserSkill(1L, 1L, 1L, "COMPLETED");
        when(userSkillRepository.findByUserId(1L)).thenReturn(Collections.singletonList(us1));

        RoadmapTopic t1 = RoadmapTopic.builder().id(101L).topicName("Python").build();
        UserTopicProgress utp = UserTopicProgress.builder().topic(t1).status(TopicStatus.COMPLETED).build();
        when(topicProgressRepository.findByUserIdAndStatus(userId, TopicStatus.COMPLETED))
            .thenReturn(Collections.singletonList(utp));

        CareerTrack track = CareerTrack.builder().id(1L).name("Backend Developer").build();
        UserRoadmapProgress urp = UserRoadmapProgress.builder().careerTrack(track).build();
        when(roadmapProgressRepository.findByUserId(userId)).thenReturn(Collections.singletonList(urp));

        RoadmapStage stage = RoadmapStage.builder().careerTrack(track).stageName("Foundation").build();
        RoadmapTopic cppTopic = RoadmapTopic.builder().topicName("C++").stage(stage).build();
        when(topicRepository.findAllByCareerTrackId(1L)).thenReturn(Collections.singletonList(cppTopic));

        JobMatchRequest request = JobMatchRequest.builder()
            .userId(userId)
            .jobId(10L)
            .build();

        JobMatchDTO result = jobMatchService.matchJob(userId, request);

        assertNotNull(result);
        assertEquals(66.7, result.getMatchPercentage());
        assertEquals(1, result.getMissingSkills().size());
        assertTrue(result.getMissingSkills().contains("C++"));
        assertEquals("GOOD", result.getMatchLevel());
        assertEquals(1, result.getRecommendedTopics().size());
        assertEquals("C++ (Backend Developer -> Foundation)", result.getRecommendedTopics().get(0));
    }
}
