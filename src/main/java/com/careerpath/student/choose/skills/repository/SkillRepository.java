package com.careerpath.student.choose.skills.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.careerpath.student.choose.skills.entity.Skill;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findBySkillNameIgnoreCase(String skillName);

    @Query("SELECT s FROM Skill s JOIN s.careerTracks t WHERE t.id = :trackId")
    List<Skill> findAllByCareerTrackId(@Param("trackId") Long trackId);
}