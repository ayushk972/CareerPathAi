package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.DashboardDTO;

public interface DashboardService {
    DashboardDTO getDashboard(Integer userId);
}
