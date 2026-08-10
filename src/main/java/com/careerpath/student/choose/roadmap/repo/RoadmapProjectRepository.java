package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.Difficulty;
import com.careerpath.student.choose.roadmap.entity.RoadmapProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoadmapProjectRepository extends JpaRepository<RoadmapProject, Long> {
    List<RoadmapProject> findByCareerTrackId(Long careerTrackId);
    List<RoadmapProject> findByCareerTrackIdAndDifficulty(Long careerTrackId, Difficulty difficulty);
    long countByCareerTrackId(Long careerTrackId);
}
