package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.AiRecommendationDTO;
import com.careerpath.student.choose.roadmap.dto.AiMentorContextPayloadDTO;

public interface AiMentorRoadmapService {
    AiRecommendationDTO getNextTopicRecommendation(Integer userId);
    AiRecommendationDTO predictCompletionDate(Integer userId, Long trackId);
    AiRecommendationDTO getProjectSuggestion(Integer userId);
    AiRecommendationDTO explainProgress(Integer userId);
    AiMentorContextPayloadDTO getAiMentorContext(Integer userId, Long trackId);
}
