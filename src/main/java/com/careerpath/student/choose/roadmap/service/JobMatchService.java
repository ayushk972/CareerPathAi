package com.careerpath.student.choose.roadmap.service;

import com.careerpath.student.choose.roadmap.dto.JobMatchDTO;
import com.careerpath.student.choose.roadmap.dto.JobMatchRequest;
import java.util.List;

public interface JobMatchService {
    JobMatchDTO matchJob(Integer userId, JobMatchRequest request);
    List<JobMatchDTO> matchAllJobs(Integer userId);
}
