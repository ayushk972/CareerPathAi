package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.RoadmapTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoadmapTopicRepository extends JpaRepository<RoadmapTopic, Long> {
    List<RoadmapTopic> findByStageIdOrderByDisplayOrderAsc(Long stageId);

    @Query("SELECT t FROM RoadmapTopic t WHERE t.stage.careerTrack.id = :trackId ORDER BY t.stage.stageOrder ASC, t.displayOrder ASC")
    List<RoadmapTopic> findAllByCareerTrackId(@Param("trackId") Long trackId);

    @Query("SELECT COUNT(t) FROM RoadmapTopic t WHERE t.stage.careerTrack.id = :trackId")
    long countByCareerTrackId(@Param("trackId") Long trackId);

    @Query("SELECT COUNT(t) FROM RoadmapTopic t WHERE t.stage.id = :stageId")
    long countByStageId(@Param("stageId") Long stageId);
}
