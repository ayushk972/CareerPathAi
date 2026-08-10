package com.careerpath.student.choose.roadmap.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.careerpath.student.choose.roadmap.entity.Roadmap;

@Repository
public interface RoadmapRepository
        extends JpaRepository<Roadmap, Long> {

}