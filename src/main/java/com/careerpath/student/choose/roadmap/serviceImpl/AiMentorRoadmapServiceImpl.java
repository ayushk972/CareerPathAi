package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.AiRecommendationDTO;
import com.careerpath.student.choose.roadmap.dto.AiMentorContextPayloadDTO;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.AiMentorRoadmapService;
import com.careerpath.student.choose.roadmap.service.CareerReadinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiMentorRoadmapServiceImpl implements AiMentorRoadmapService {

    private final UserRoadmapProgressRepository progressRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final RoadmapTopicRepository topicRepository;
    private final RoadmapStageRepository stageRepository;
    private final CareerReadinessService careerReadinessService;
    private final RestTemplate restTemplate;

    @Value("${groq.api.key:}")
    private String groqApiKey;

    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "llama-3.3-70b-versatile";

    @Override
    public AiRecommendationDTO getNextTopicRecommendation(Integer userId) {
        List<UserRoadmapProgress> activeRoadmaps = progressRepository.findByUserId(userId)
            .stream().filter(r -> r.getStatus() == RoadmapStatus.ACTIVE).collect(Collectors.toList());

        if (activeRoadmaps.isEmpty()) {
            return AiRecommendationDTO.builder()
                .type("NEXT_TOPIC")
                .recommendation("Please enroll in a career track to get topic recommendations.")
                .suggestedActions(List.of("Browse career tracks at /api/tracks", "Enroll via POST /api/roadmap/enroll"))
                .build();
        }

        UserRoadmapProgress urp = activeRoadmaps.get(0);
        Long trackId = urp.getCareerTrack().getId();

        List<UserTopicProgress> unlocked = topicProgressRepository
            .findByUserIdAndStatus(userId, TopicStatus.UNLOCKED).stream()
            .filter(utp -> utp.getTopic().getStage().getCareerTrack().getId().equals(trackId))
            .collect(Collectors.toList());

        if (unlocked.isEmpty()) {
            return AiRecommendationDTO.builder()
                .type("NEXT_TOPIC")
                .recommendation("All topics are locked or completed. Great job!")
                .suggestedActions(List.of("Explore advanced projects", "Practice mock interviews"))
                .build();
        }

        UserTopicProgress next = unlocked.get(0);
        String topicName = next.getTopic().getTopicName();
        String trackName = urp.getCareerTrack().getName();
        double progress = urp.getOverallProgressPercent() != null ? urp.getOverallProgressPercent() : 0;

        String prompt = String.format(
            "A student is learning %s and is at %.1f%% overall progress. " +
            "Their next recommended topic is '%s'. " +
            "Give a brief, encouraging 2-sentence explanation of why this topic is important and " +
            "how to approach it. Be concise and motivating.",
            trackName, progress, topicName);

        String aiResponse = callGroqApi(prompt);

        return AiRecommendationDTO.builder()
            .type("NEXT_TOPIC")
            .recommendation("Study: " + topicName)
            .reasoning(aiResponse)
            .suggestedActions(List.of(
                "Complete the topic resources",
                "Practice hands-on coding",
                "Pass the assessment to unlock next topics"))
            .build();
    }

    @Override
    public AiRecommendationDTO predictCompletionDate(Integer userId, Long trackId) {
        UserRoadmapProgress urp = progressRepository.findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("Not enrolled in this track"));

        long completedTopics = topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId);
        long totalTopics = topicRepository.countByCareerTrackId(trackId);
        long remaining = totalTopics - completedTopics;
        int dailyHours = urp.getDailyStudyHours() != null ? urp.getDailyStudyHours() : 2;
        long daysLeft = remaining * 5 / dailyHours + 1;

        String estimatedDate = urp.getEstimatedCompletionDate() != null
            ? urp.getEstimatedCompletionDate().toString()
            : java.time.LocalDate.now().plusDays(daysLeft).toString();

        return AiRecommendationDTO.builder()
            .type("COMPLETION_PREDICTION")
            .recommendation("Estimated completion: " + estimatedDate)
            .reasoning(String.format("You have completed %d of %d topics. With %d hours/day, " +
                "approximately %d days remain.", completedTopics, totalTopics, dailyHours, daysLeft))
            .estimatedCompletionDate(estimatedDate)
            .suggestedActions(List.of(
                "Increase daily study hours to finish earlier",
                "Focus on unlocked topics",
                "Complete assessments to unlock more topics"))
            .build();
    }

    @Override
    public AiRecommendationDTO getProjectSuggestion(Integer userId) {
        List<UserRoadmapProgress> active = progressRepository.findByUserId(userId).stream()
            .filter(r -> r.getStatus() == RoadmapStatus.ACTIVE).collect(Collectors.toList());

        String trackName = active.isEmpty() ? "your chosen track"
            : active.get(0).getCareerTrack().getName();

        double progress = active.isEmpty() ? 0
            : active.get(0).getOverallProgressPercent();

        String prompt = String.format(
            "Suggest one specific project idea for a student learning %s who is %.0f%% through the curriculum. " +
            "Give just the project title and a 1-sentence description.", trackName, progress);

        String aiResponse = callGroqApi(prompt);

        return AiRecommendationDTO.builder()
            .type("PROJECT_SUGGESTION")
            .recommendation(aiResponse)
            .suggestedActions(List.of(
                "Build the project step by step",
                "Push to GitHub for portfolio",
                "Deploy to cloud for visibility"))
            .build();
    }

    @Override
    public AiRecommendationDTO explainProgress(Integer userId) {
        List<UserRoadmapProgress> roadmaps = progressRepository.findByUserId(userId);
        if (roadmaps.isEmpty()) {
            return AiRecommendationDTO.builder()
                .type("PROGRESS_SUMMARY")
                .recommendation("You have not enrolled in any career track yet. Start your journey today!")
                .build();
        }

        StringBuilder sb = new StringBuilder();
        for (UserRoadmapProgress urp : roadmaps) {
            sb.append(urp.getCareerTrack().getName())
                .append(": ").append(urp.getOverallProgressPercent()).append("% | ");
        }

        return AiRecommendationDTO.builder()
            .type("PROGRESS_SUMMARY")
            .recommendation("Your roadmap progress: " + sb.toString())
            .suggestedActions(List.of(
                "Continue daily learning",
                "Complete pending assessments",
                "Build projects to reinforce learning"))
            .build();
    }

    @SuppressWarnings("unchecked")
    private String callGroqApi(String userMessage) {
        if (groqApiKey == null || groqApiKey.isBlank()) {
            return "AI mentor is not configured. Please add your Groq API key.";
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(groqApiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", MODEL);
            body.put("messages", List.of(Map.of("role", "user", "content", userMessage)));
            body.put("max_tokens", 200);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(GROQ_URL, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return message.get("content").toString();
                }
            }
        } catch (Exception e) {
            return "Unable to get AI response. Please try again later.";
        }
        return "No response from AI mentor.";
    }

    @Override
    public AiMentorContextPayloadDTO getAiMentorContext(Integer userId, Long trackId) {
        UserRoadmapProgress urp;
        if (trackId == null) {
            List<UserRoadmapProgress> activeRoadmaps = progressRepository.findByUserId(userId)
                .stream().filter(r -> r.getStatus() == RoadmapStatus.ACTIVE).collect(Collectors.toList());
            if (activeRoadmaps.isEmpty()) {
                throw new RuntimeException("User is not enrolled in any active career track.");
            }
            urp = activeRoadmaps.get(0);
        } else {
            urp = progressRepository.findByUserIdAndCareerTrackId(userId, trackId)
                .orElseThrow(() -> new RuntimeException("User is not enrolled in this career track."));
        }

        Long resolvedTrackId = urp.getCareerTrack().getId();
        String trackName = urp.getCareerTrack().getName();

        List<RoadmapStage> stages = stageRepository.findByCareerTrackIdOrderByStageOrderAsc(resolvedTrackId);
        String currentStageName = "Job Ready";
        for (RoadmapStage stage : stages) {
            long totalInStage = topicRepository.countByStageId(stage.getId());
            long completedInStage = topicProgressRepository.countCompletedByUserIdAndStageId(userId, stage.getId());
            if (completedInStage < totalInStage) {
                currentStageName = stage.getStageName();
                break;
            }
        }

        List<UserTopicProgress> allProgress = topicProgressRepository.findByUserIdAndTrackId(userId, resolvedTrackId);
        String nextLockedTopicName = null;
        for (UserTopicProgress utp : allProgress) {
            if (utp.getStatus() == TopicStatus.LOCKED) {
                nextLockedTopicName = utp.getTopic().getTopicName();
                break;
            }
        }

        double readinessScore = 0.0;
        try {
            readinessScore = careerReadinessService.getScore(userId).getTotalScore();
        } catch (Exception e) {
            // fallback
        }

        long completedTopics = topicProgressRepository.countCompletedByUserIdAndTrackId(userId, resolvedTrackId);
        long totalTopics = topicRepository.countByCareerTrackId(resolvedTrackId);

        return AiMentorContextPayloadDTO.builder()
            .userId(userId)
            .careerTrackId(resolvedTrackId)
            .careerTrackName(trackName)
            .currentStageName(currentStageName)
            .overallProgressPercent(urp.getOverallProgressPercent())
            .nextLockedTopicName(nextLockedTopicName)
            .careerReadinessScore(readinessScore)
            .completedTopicsCount(completedTopics)
            .totalTopicsCount(totalTopics)
            .build();
    }
}
