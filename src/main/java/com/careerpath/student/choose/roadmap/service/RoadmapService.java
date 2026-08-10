package com.careerpath.student.choose.roadmap.service;

import java.util.List;

import com.careerpath.student.choose.roadmap.dto.RoadmapDTO;
import com.careerpath.student.choose.roadmap.entity.Roadmap;

public interface RoadmapService {

    Roadmap createRoadmap(RoadmapDTO dto);

    List<Roadmap> getAllRoadmaps();

    Roadmap getRoadmapById(Long id);

    Roadmap updateRoadmap(Long id, RoadmapDTO dto);

    void deleteRoadmap(Long id);
}