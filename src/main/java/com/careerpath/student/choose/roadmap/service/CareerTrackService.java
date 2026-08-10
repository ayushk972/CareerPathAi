package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.*;
import java.util.List;

public interface CareerTrackService {
    List<CareerTrackDTO> getAllTracks();
    CareerTrackDTO getTrackById(Long id);
    CareerTrackDTO getTrackWithProgress(Long trackId, Integer userId);
    List<RoadmapTopicDTO> getTopicsByTrack(Long trackId, Integer userId);
    List<ProjectUnlockDTO> getProjectsByTrack(Long trackId, Integer userId);
    List<LearningResourceDTO> getResourcesByTrack(Long trackId);
}
