package com.careerpath.student.choose.profile;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long>{
	
	Optional<Profile> findByUserId(Integer userId);
	
	Optional<Profile> findByUserEmail(String email);
	
	boolean existsByUserId(Integer userId);

}
