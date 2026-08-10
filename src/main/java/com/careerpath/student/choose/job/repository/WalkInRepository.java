package com.careerpath.student.choose.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.careerpath.student.choose.job.entity.WalkInPoster;


@Repository
public interface WalkInRepository extends JpaRepository<WalkInPoster, Long> {

}
