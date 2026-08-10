package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.CareerReadinessDTO;

public interface CareerReadinessService {
    CareerReadinessDTO calculateScore(Integer userId);
    CareerReadinessDTO getScore(Integer userId);
}
