package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AssessmentRepository extends JpaRepository<Assessment, Long> {
    Optional<Assessment> findByTopicId(Long topicId);
}
