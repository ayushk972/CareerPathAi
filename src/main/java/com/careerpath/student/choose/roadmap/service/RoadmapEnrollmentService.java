package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.*;
import java.util.List;

public interface RoadmapEnrollmentService {
    UserProgressDTO enrollUser(Integer userId, EnrollRoadmapRequest request);
    UserProgressDTO getUserRoadmap(Integer userId, Long trackId);
    List<UserProgressDTO> getAllUserRoadmaps(Integer userId);
    void pauseRoadmap(Integer userId, Long trackId);
    void resumeRoadmap(Integer userId, Long trackId);
    UserProgressDTO getMyRoadmap(String email);
}
