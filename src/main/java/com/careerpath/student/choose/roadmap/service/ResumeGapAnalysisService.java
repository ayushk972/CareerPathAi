package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.GapAnalysisDTO;

public interface ResumeGapAnalysisService {
    GapAnalysisDTO analyzeGap(Integer userId, Long trackId);
}
