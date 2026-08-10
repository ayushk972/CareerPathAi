package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.RoadmapStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoadmapStageRepository extends JpaRepository<RoadmapStage, Long> {
    List<RoadmapStage> findByCareerTrackIdOrderByStageOrderAsc(Long careerTrackId);
    long countByCareerTrackId(Long careerTrackId);
}
