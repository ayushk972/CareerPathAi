package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final ProgressService progressService;
    private final RoadmapEnrollmentService enrollmentService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public AssessmentResponseDTO getAssessmentByTopicId(Long topicId) {
        Assessment assessment = assessmentRepository.findByTopicId(topicId)
            .orElseThrow(() -> new RuntimeException("Assessment not found for topic id: " + topicId));

        List<QuizQuestionDTO> quizQuestions = new ArrayList<>();
        String codingProblemDescription = null;

        if (assessment.getType() == AssessmentType.QUIZ) {
            try {
                List<Map<String, Object>> questions = objectMapper.readValue(
                    assessment.getQuestionsBankJson(),
                    new TypeReference<List<Map<String, Object>>>() {}
                );
                for (int i = 0; i < questions.size(); i++) {
                    Map<String, Object> q = questions.get(i);
                    @SuppressWarnings("unchecked")
                    List<String> options = (List<String>) q.get("options");
                    quizQuestions.add(QuizQuestionDTO.builder()
                        .questionIndex(i)
                        .questionText((String) q.get("question"))
                        .options(options)
                        .build());
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to parse quiz questions", e);
            }
        } else if (assessment.getType() == AssessmentType.CODING) {
            try {
                Map<String, Object> codingSpec = objectMapper.readValue(
                    assessment.getQuestionsBankJson(),
                    new TypeReference<Map<String, Object>>() {}
                );
                codingProblemDescription = (String) codingSpec.get("problemDescription");
            } catch (Exception e) {
                throw new RuntimeException("Failed to parse coding spec", e);
            }
        }

        return AssessmentResponseDTO.builder()
            .id(assessment.getId())
            .topicId(topicId)
            .title(assessment.getTitle())
            .description(assessment.getDescription())
            .type(assessment.getType())
            .passingScore(assessment.getPassingScore())
            .totalQuestions(assessment.getTotalQuestions())
            .quizQuestions(quizQuestions)
            .codingProblemDescription(codingProblemDescription)
            .build();
    }

    @Override
    @Transactional
    public AssessmentSubmissionResponse submitAssessment(Integer userId, AssessmentSubmissionRequest request) {
        Long topicId = request.getTopicId();
        Assessment assessment = assessmentRepository.findByTopicId(topicId)
            .orElseThrow(() -> new RuntimeException("Assessment not found for topic id: " + topicId));

        UserTopicProgress utp = topicProgressRepository.findByUserIdAndTopicId(userId, topicId)
            .orElseThrow(() -> new RuntimeException("Topic progress not found. Are you enrolled in this track?"));

        if (utp.getStatus() == TopicStatus.LOCKED) {
            throw new RuntimeException("Topic is locked. Complete prerequisites first.");
        }

        int score = 0;
        boolean passed = false;

        if (assessment.getType() == AssessmentType.QUIZ) {
            try {
                List<Map<String, Object>> questions = objectMapper.readValue(
                    assessment.getQuestionsBankJson(),
                    new TypeReference<List<Map<String, Object>>>() {}
                );
                int total = questions.size();
                int correct = 0;
                Map<Integer, String> userAnswers = request.getQuizAnswers();
                if (userAnswers != null) {
                    for (int i = 0; i < total; i++) {
                        Map<String, Object> q = questions.get(i);
                        String correctAns = (String) q.get("correctAnswer");
                        String userAns = userAnswers.get(i);
                        if (userAns != null && correctAns != null && userAns.trim().equalsIgnoreCase(correctAns.trim())) {
                            correct++;
                        }
                    }
                }
                score = total > 0 ? (correct * 100) / total : 0;
                passed = score >= assessment.getPassingScore();
            } catch (Exception e) {
                throw new RuntimeException("Failed to grade quiz", e);
            }
        } else if (assessment.getType() == AssessmentType.CODING) {
            try {
                Map<String, Object> codingSpec = objectMapper.readValue(
                    assessment.getQuestionsBankJson(),
                    new TypeReference<Map<String, Object>>() {}
                );
                String expected = (String) codingSpec.get("expectedOutput");
                String userOutput = request.getCodingOutput();
                passed = userOutput != null && expected != null && userOutput.trim().equalsIgnoreCase(expected.trim());
                score = passed ? 100 : 0;
            } catch (Exception e) {
                throw new RuntimeException("Failed to grade coding check", e);
            }
        }

        UserProgressDTO updatedProgress;
        String message;

        if (passed) {
            updatedProgress = progressService.completeTopic(userId, TopicCompleteRequest.builder()
                .topicId(topicId)
                .assessmentScore(score)
                .skipAssessment(true)
                .build());
            message = "Congratulations! You passed the assessment with a score of " + score + "% and completed the topic.";
        } else {
            utp.setAssessmentScore(score);
            utp.setStatus(TopicStatus.IN_PROGRESS);
            topicProgressRepository.save(utp);

            Long trackId = utp.getTopic().getStage().getCareerTrack().getId();
            updatedProgress = enrollmentService.getUserRoadmap(userId, trackId);
            message = "Assessment failed with a score of " + score + "%. The passing score is " + assessment.getPassingScore() + "%. Please try again.";
        }

        return AssessmentSubmissionResponse.builder()
            .passed(passed)
            .score(score)
            .message(message)
            .userProgress(updatedProgress)
            .build();
    }
}
