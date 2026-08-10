package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.CareerTrack;
import com.careerpath.student.choose.roadmap.entity.DemandLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CareerTrackRepository extends JpaRepository<CareerTrack, Long> {
    Optional<CareerTrack> findByName(String name);
    List<CareerTrack> findByDemandLevel(DemandLevel demandLevel);
    boolean existsByName(String name);
}
