package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.CareerReadinessScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CareerReadinessScoreRepository extends JpaRepository<CareerReadinessScore, Long> {
    Optional<CareerReadinessScore> findByUserId(Integer userId);
}
