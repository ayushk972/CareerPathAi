package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.AssessmentResponseDTO;
import com.careerpath.student.choose.roadmap.dto.AssessmentSubmissionRequest;
import com.careerpath.student.choose.roadmap.dto.AssessmentSubmissionResponse;

public interface AssessmentService {
    AssessmentResponseDTO getAssessmentByTopicId(Long topicId);
    AssessmentSubmissionResponse submitAssessment(Integer userId, AssessmentSubmissionRequest request);
}
