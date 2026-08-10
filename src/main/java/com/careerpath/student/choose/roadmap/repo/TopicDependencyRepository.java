package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.TopicDependency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TopicDependencyRepository extends JpaRepository<TopicDependency, Long> {
    List<TopicDependency> findByTopicId(Long topicId);
    List<TopicDependency> findByPrerequisiteTopicId(Long prerequisiteTopicId);
    boolean existsByTopicIdAndPrerequisiteTopicId(Long topicId, Long prerequisiteTopicId);
    void deleteByTopicId(Long topicId);
}
