package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.*;
import java.util.List;

public interface ProgressService {
    UserProgressDTO completeTopic(Integer userId, TopicCompleteRequest request);
    RoadmapStageDTO getStageProgress(Integer userId, Long stageId);
    Double getOverallProgress(Integer userId, Long trackId);
    List<RoadmapStageDTO> getAllStagesProgress(Integer userId, Long trackId);
    List<RoadmapTopicDTO> getUnlockedTopics(Integer userId, Long trackId);
    CurrentPositionDTO getCurrentPosition(Integer userId, Long trackId);
    void updateCurrentPosition(Integer userId, Long trackId, Long topicId);
    UserProgressDTO startTopic(Integer userId, Long topicId);
}


