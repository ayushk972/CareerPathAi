package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.UserRoadmapProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoadmapProgressRepository extends JpaRepository<UserRoadmapProgress, Long> {
    Optional<UserRoadmapProgress> findByUserIdAndCareerTrackId(Integer userId, Long careerTrackId);
    List<UserRoadmapProgress> findByUserId(Integer userId);
    boolean existsByUserIdAndCareerTrackId(Integer userId, Long careerTrackId);
    List<UserRoadmapProgress> findByCareerTrackId(Long careerTrackId);
}
