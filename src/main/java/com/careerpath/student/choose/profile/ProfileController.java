package com.careerpath.student.choose.profile;



import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpath.student.choose.profile.dto.ProfileResponse;
import com.careerpath.student.choose.profile.dto.UpdateProfileRequest;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/profile")
@CrossOrigin(origins = "*")
public class ProfileController {
	
	private final ProfileService profileService;
	
	@GetMapping
	public ResponseEntity<?> getProfile() {
		try {
			String email = getLoggedInEmail();
			ProfileResponse response = profileService.getProfile(email);
			return ResponseEntity.ok(response);
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}

	
	@PutMapping
	public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request) {
		try {
			String email = getLoggedInEmail();
			ProfileResponse response = profileService.updateProfile(email, request);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	
	
	@GetMapping("/completion")
    public ResponseEntity<?> getProfileCompletion() {
        try {
            String email = getLoggedInEmail();
            ProfileResponse response = profileService.getProfile(email);
            return ResponseEntity.ok(
                Map.of("profileCompletion", response.getProfileCompletion())
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
	


	private String getLoggedInEmail() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth.getName();
	}

}













