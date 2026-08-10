package com.careerpath.student.choose.user;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {
	
	private final UserService userService;
	
	@GetMapping
	public ResponseEntity<User> getProfile() {
		String email = getLoggedInEmail();
		User user = userService.getProfile(email);
		return ResponseEntity.ok(user);
	}
	
	@PutMapping
	public ResponseEntity<User> updateProfile(@RequestBody UpdateProfileRequest request) {
		String email = getLoggedInEmail();
		User updatedUser = userService.updateProfile(email, request);
		return ResponseEntity.ok(updatedUser);
	}
	
	private String getLoggedInEmail() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication.getName();
	}
	
	
	
	

}
