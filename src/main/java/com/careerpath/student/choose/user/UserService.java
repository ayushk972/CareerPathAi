package com.careerpath.student.choose.user;

import org.springframework.stereotype.Service;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Data
public class UserService {
	
	private final UserRepository userRepository;
	
	public User getProfile(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found with email: " + email));
	}
	
	
	public User updateProfile(String email, UpdateProfileRequest request) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found with email: " + email));
		
		if(request.getName() != null) {
			user.setName(request.getName());
		}
		
		if(request.getCollege() != null) {
			user.setCollege(request.getCollege());
		}
		
		if(request.getBranch() != null) {
			user.setBranch(request.getBranch());
		}
		
		if(request.getYearOfStudy() != null) {
			user.setYearOfStudy(request.getYearOfStudy());
		}
		
		if(request.getCareerGoal() != null) {
			user.setCareerGoal(request.getCareerGoal());
		}
		
//		if(request.getProfileImage() != null) {
//			user.
//		}
		
		return userRepository.save(user);
		
	}
	
	

}
