package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.LearningResource;
import com.careerpath.student.choose.roadmap.entity.RoadmapResourceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {
    List<LearningResource> findByTopicId(Long topicId);
    List<LearningResource> findByTopicIdAndIsFreeTrue(Long topicId);
    List<LearningResource> findByTopicIdAndType(Long topicId, RoadmapResourceType type);
}
