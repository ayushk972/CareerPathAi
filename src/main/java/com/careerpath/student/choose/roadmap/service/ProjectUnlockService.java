package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.ProjectUnlockDTO;
import java.util.List;

public interface ProjectUnlockService {
    List<ProjectUnlockDTO> getProjectsForTrack(Integer userId, Long trackId);
    ProjectUnlockDTO checkProjectUnlock(Integer userId, Long projectId);
    List<ProjectUnlockDTO> getUnlockedProjects(Integer userId, Long trackId);
    
    // Phase 6 method
    List<ProjectUnlockDTO> getProjectsByTrackNameOrId(Integer userId, String careerTrack);
}
