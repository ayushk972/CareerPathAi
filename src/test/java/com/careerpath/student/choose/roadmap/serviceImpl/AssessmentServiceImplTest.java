package com.careerpath.student.choose.roadmap.serviceImpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceImplTest {

    @Mock
    private AssessmentRepository assessmentRepository;
    @Mock
    private UserTopicProgressRepository topicProgressRepository;
    @Mock
    private ProgressService progressService;
    @Mock
    private RoadmapEnrollmentService enrollmentService;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    private final Integer userId = 1;

    @Test
    void testGetAssessmentByTopicId_Quiz() {
        Long topicId = 10L;
        String quizJson = "[" +
            "  {" +
            "    \"question\": \"What is Java?\"," +
            "    \"options\": [\"A programming language\", \"A type of coffee\", \"A web browser\"]," +
            "    \"correctAnswer\": \"A programming language\"" +
            "  }" +
            "]";

        Assessment assessment = Assessment.builder()
            .id(1L)
            .title("Java Intro Quiz")
            .description("Basic quiz")
            .type(AssessmentType.QUIZ)
            .passingScore(100)
            .totalQuestions(1)
            .questionsBankJson(quizJson)
            .build();

        when(assessmentRepository.findByTopicId(topicId)).thenReturn(Optional.of(assessment));

        AssessmentResponseDTO response = assessmentService.getAssessmentByTopicId(topicId);

        assertNotNull(response);
        assertEquals("Java Intro Quiz", response.getTitle());
        assertEquals(AssessmentType.QUIZ, response.getType());
        assertEquals(1, response.getQuizQuestions().size());
        assertEquals("What is Java?", response.getQuizQuestions().get(0).getQuestionText());
        assertEquals(3, response.getQuizQuestions().get(0).getOptions().size());
        assertNull(response.getCodingProblemDescription());
    }

    @Test
    void testGetAssessmentByTopicId_Coding() {
        Long topicId = 11L;
        String codingJson = "{" +
            "  \"problemDescription\": \"Write a program that prints Hello.\"," +
            "  \"expectedOutput\": \"Hello\"" +
            "}";

        Assessment assessment = Assessment.builder()
            .id(2L)
            .title("Java Coding Check")
            .description("Print hello")
            .type(AssessmentType.CODING)
            .passingScore(100)
            .totalQuestions(1)
            .questionsBankJson(codingJson)
            .build();

        when(assessmentRepository.findByTopicId(topicId)).thenReturn(Optional.of(assessment));

        AssessmentResponseDTO response = assessmentService.getAssessmentByTopicId(topicId);

        assertNotNull(response);
        assertEquals("Java Coding Check", response.getTitle());
        assertEquals(AssessmentType.CODING, response.getType());
        assertEquals("Write a program that prints Hello.", response.getCodingProblemDescription());
        assertTrue(response.getQuizQuestions().isEmpty());
    }

    @Test
    void testSubmitAssessment_QuizPass() {
        Long topicId = 10L;
        String quizJson = "[" +
            "  {" +
            "    \"question\": \"What is Java?\"," +
            "    \"options\": [\"A programming language\", \"A type of coffee\"]," +
            "    \"correctAnswer\": \"A programming language\"" +
            "  }" +
            "]";

        Assessment assessment = Assessment.builder()
            .id(1L)
            .type(AssessmentType.QUIZ)
            .passingScore(100)
            .totalQuestions(1)
            .questionsBankJson(quizJson)
            .build();

        RoadmapTopic topic = RoadmapTopic.builder().id(topicId).topicName("Java Basics").build();
        UserTopicProgress utp = UserTopicProgress.builder()
            .userId(userId)
            .topic(topic)
            .status(TopicStatus.UNLOCKED)
            .build();

        when(assessmentRepository.findByTopicId(topicId)).thenReturn(Optional.of(assessment));
        when(topicProgressRepository.findByUserIdAndTopicId(userId, topicId)).thenReturn(Optional.of(utp));

        UserProgressDTO mockProgress = UserProgressDTO.builder().overallProgressPercent(5.0).build();
        when(progressService.completeTopic(eq(userId), any(TopicCompleteRequest.class))).thenReturn(mockProgress);

        AssessmentSubmissionRequest request = AssessmentSubmissionRequest.builder()
            .topicId(topicId)
            .quizAnswers(Map.of(0, "A programming language"))
            .build();

        AssessmentSubmissionResponse response = assessmentService.submitAssessment(userId, request);

        assertNotNull(response);
        assertTrue(response.getPassed());
        assertEquals(100, response.getScore());
        assertEquals(mockProgress, response.getUserProgress());
    }

    @Test
    void testSubmitAssessment_QuizFail() {
        Long topicId = 10L;
        String quizJson = "[" +
            "  {" +
            "    \"question\": \"What is Java?\"," +
            "    \"options\": [\"A programming language\", \"A type of coffee\"]," +
            "    \"correctAnswer\": \"A programming language\"" +
            "  }" +
            "]";

        Assessment assessment = Assessment.builder()
            .id(1L)
            .type(AssessmentType.QUIZ)
            .passingScore(100)
            .totalQuestions(1)
            .questionsBankJson(quizJson)
            .build();

        CareerTrack track = CareerTrack.builder().id(1L).name("Java Full Stack").build();
        RoadmapStage stage = RoadmapStage.builder().careerTrack(track).build();
        RoadmapTopic topic = RoadmapTopic.builder().id(topicId).topicName("Java Basics").stage(stage).build();
        UserTopicProgress utp = UserTopicProgress.builder()
            .userId(userId)
            .topic(topic)
            .status(TopicStatus.UNLOCKED)
            .build();

        when(assessmentRepository.findByTopicId(topicId)).thenReturn(Optional.of(assessment));
        when(topicProgressRepository.findByUserIdAndTopicId(userId, topicId)).thenReturn(Optional.of(utp));

        UserProgressDTO mockProgress = UserProgressDTO.builder().overallProgressPercent(0.0).build();
        when(enrollmentService.getUserRoadmap(userId, 1L)).thenReturn(mockProgress);

        AssessmentSubmissionRequest request = AssessmentSubmissionRequest.builder()
            .topicId(topicId)
            .quizAnswers(Map.of(0, "A type of coffee"))
            .build();

        AssessmentSubmissionResponse response = assessmentService.submitAssessment(userId, request);

        assertNotNull(response);
        assertFalse(response.getPassed());
        assertEquals(0, response.getScore());
        verify(topicProgressRepository).save(argThat(p -> p.getStatus() == TopicStatus.IN_PROGRESS && p.getAssessmentScore() == 0));
    }

    @Test
    void testSubmitAssessment_CodingPass() {
        Long topicId = 11L;
        String codingJson = "{" +
            "  \"problemDescription\": \"Write a program that prints Hello.\"," +
            "  \"expectedOutput\": \"Hello\"" +
            "}";

        Assessment assessment = Assessment.builder()
            .id(2L)
            .type(AssessmentType.CODING)
            .passingScore(100)
            .totalQuestions(1)
            .questionsBankJson(codingJson)
            .build();

        RoadmapTopic topic = RoadmapTopic.builder().id(topicId).topicName("Coding Introduction").build();
        UserTopicProgress utp = UserTopicProgress.builder()
            .userId(userId)
            .topic(topic)
            .status(TopicStatus.UNLOCKED)
            .build();

        when(assessmentRepository.findByTopicId(topicId)).thenReturn(Optional.of(assessment));
        when(topicProgressRepository.findByUserIdAndTopicId(userId, topicId)).thenReturn(Optional.of(utp));

        UserProgressDTO mockProgress = UserProgressDTO.builder().overallProgressPercent(10.0).build();
        when(progressService.completeTopic(eq(userId), any(TopicCompleteRequest.class))).thenReturn(mockProgress);

        AssessmentSubmissionRequest request = AssessmentSubmissionRequest.builder()
            .topicId(topicId)
            .codingOutput(" Hello ") // trimmed check should pass
            .build();

        AssessmentSubmissionResponse response = assessmentService.submitAssessment(userId, request);

        assertNotNull(response);
        assertTrue(response.getPassed());
        assertEquals(100, response.getScore());
        assertEquals(mockProgress, response.getUserProgress());
    }

    @Test
    void testSubmitAssessment_LockedTopic() {
        Long topicId = 12L;
        RoadmapTopic topic = RoadmapTopic.builder().id(topicId).topicName("Advanced Java").build();
        UserTopicProgress utp = UserTopicProgress.builder()
            .userId(userId)
            .topic(topic)
            .status(TopicStatus.LOCKED)
            .build();

        when(assessmentRepository.findByTopicId(topicId)).thenReturn(Optional.of(Assessment.builder().build()));
        when(topicProgressRepository.findByUserIdAndTopicId(userId, topicId)).thenReturn(Optional.of(utp));

        AssessmentSubmissionRequest request = AssessmentSubmissionRequest.builder().topicId(topicId).build();

        assertThrows(RuntimeException.class, () -> assessmentService.submitAssessment(userId, request));
    }
}
