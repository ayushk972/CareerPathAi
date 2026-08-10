package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.DsaProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DsaProgressRepository extends JpaRepository<DsaProgress, Long> {
    Optional<DsaProgress> findByUserId(Long userId);
}
