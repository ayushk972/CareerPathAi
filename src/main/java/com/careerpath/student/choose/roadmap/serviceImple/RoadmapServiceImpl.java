package com.careerpath.student.choose.roadmap.serviceImple;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.careerpath.student.choose.exception.ResourceNotFoundException;
import com.careerpath.student.choose.roadmap.dto.RoadmapDTO;
import com.careerpath.student.choose.roadmap.entity.Roadmap;
import com.careerpath.student.choose.roadmap.repo.RoadmapRepository;
import com.careerpath.student.choose.roadmap.service.RoadmapService;

@Service
public class RoadmapServiceImpl implements RoadmapService {

    @Autowired
    private RoadmapRepository roadmapRepository;

    @Override
    public Roadmap createRoadmap(RoadmapDTO dto) {

        Roadmap roadmap = new Roadmap();

        roadmap.setCareerName(dto.getCareerName());
        roadmap.setDescription(dto.getDescription());
        roadmap.setEstimatedMonths(dto.getEstimatedMonths());

        return roadmapRepository.save(roadmap);
    }

    @Override
    public List<Roadmap> getAllRoadmaps() {
        return roadmapRepository.findAll();
    }

    @Override
    public Roadmap getRoadmapById(Long id) {

        return roadmapRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Roadmap not found"));
    }

    @Override
    public Roadmap updateRoadmap(Long id, RoadmapDTO dto) {

        Roadmap roadmap = getRoadmapById(id);

        roadmap.setCareerName(dto.getCareerName());
        roadmap.setDescription(dto.getDescription());
        roadmap.setEstimatedMonths(dto.getEstimatedMonths());

        return roadmapRepository.save(roadmap);
    }

    @Override
    public void deleteRoadmap(Long id) {

        Roadmap roadmap = getRoadmapById(id);

        roadmapRepository.delete(roadmap);
    }
}