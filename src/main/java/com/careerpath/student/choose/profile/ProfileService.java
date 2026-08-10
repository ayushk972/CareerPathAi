package com.careerpath.student.choose.profile;

import org.springframework.stereotype.Service;

import com.careerpath.student.choose.profile.dto.ProfileResponse;
import com.careerpath.student.choose.profile.dto.UpdateProfileRequest;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileService {
	
	private final ProfileRepository profileRepository;
	private final UserRepository userRepository;
	private final SkillRepository skillRepository;
	private final UserSkillRepository userSkillRepository;
	
	//Get profile by logged in user email
	public ProfileResponse getProfile(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not Found."));
		
		//If profile doesn't exist yet, create empty one
		Profile profile = profileRepository.findByUserId(user.getId())
				.orElseGet(() -> createEmptyProfile(user));
		
		return mapToResponse(user, profile);
	}

	//Update profile
	public ProfileResponse updateProfile(String email, UpdateProfileRequest request) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		//Get Existing profile or create new
		Profile profile = profileRepository.findByUserId(user.getId())
				.orElseGet(() -> createEmptyProfile(user));
		
		//update User table fields
		if(request.getName() != null) user.setName(request.getName());
		if(request.getCollege() != null) user.setCollege(request.getCollege());
		if(request.getBranch() != null) user.setBranch(request.getBranch());
		if(request.getYearOfStudy() != null) user.setYearOfStudy(request.getYearOfStudy());
		if(request.getCareerGoal() != null) user.setCareerGoal(request.getCareerGoal());
		userRepository.save(user);
		
		//Update Profile table fields
		if(request.getPhone() != null) profile.setPhone(request.getPhone());
		if(request.getGender() != null) profile.setGender(request.getGender());
		if(request.getDateOfBirth() != null) profile.setDateOfBirth(request.getDateOfBirth());
		if(request.getCity() != null) profile.setCity(request.getCity());
		if(request.getState() != null) profile.setState(request.getState());
		if(request.getCollege() != null) profile.setCollege(request.getCollege());
		if(request.getBranch() != null) profile.setBranch(request.getBranch());
		if (request.getYearOfStudy() != null) profile.setYearOfStudy(request.getYearOfStudy());
        if (request.getCgpa() != null) profile.setCgpa(request.getCgpa());
        if (request.getPassingYear() != null) profile.setPassingYear(request.getPassingYear());
        if (request.getCareerGoal() != null) profile.setCareerGoal(request.getCareerGoal());
        if (request.getSkills() != null) {
            profile.setSkills(request.getSkills());
            syncProfileSkillsToUserSkills(user.getId(), request.getSkills(), profile.getCareerGoal());
        }
        if (request.getLinkedinUrl() != null) profile.setLinkedinUrl(request.getLinkedinUrl());
        if (request.getGithubUrl() != null) profile.setGithubUrl(request.getGithubUrl());
        if (request.getPortfolioUrl() != null) profile.setPortfolioUrl(request.getPortfolioUrl());

		
        // calculate profile completion
        profile.setProfileCompletion(calculateCompletion(user, profile));
        
        profileRepository.save(profile);
        
        return mapToResponse(user, profile);
        
	}
	
	
	// Auto create empty profile when user registers
    public Profile createEmptyProfile(User user) {
        Profile profile = new Profile();
        profile.setUser(user);
        profile.setCollege(user.getCollege());
        profile.setBranch(user.getBranch());
        profile.setYearOfStudy(user.getYearOfStudy());
        profile.setCareerGoal(user.getCareerGoal());
        profile.setProfileCompletion(20); // 20% just for registering
        return profileRepository.save(profile);
    }
    
    
    
 // Calculate profile completion percentage
    private int calculateCompletion(User user, Profile profile) {
        int score = 0;

        // Each field adds points — total 10 fields = 10 x 10 = 100%
        if (user.getName() != null && !user.getName().isEmpty()) score += 10;
        if (user.getEmail() != null && !user.getEmail().isEmpty()) score += 10;
        if (profile.getPhone() != null) score += 10;
        if (profile.getGender() != null) score += 10;
        if (profile.getDateOfBirth() != null) score += 10;
        if (profile.getCity() != null) score += 10;
        if (profile.getCollege() != null) score += 10;
        if (profile.getCgpa() != null) score += 10;
        if (profile.getSkills() != null) score += 10;
        if (profile.getLinkedinUrl() != null || profile.getGithubUrl() != null) score += 10;

        return score;
    }
	
    
 // Map Profile + User → ProfileResponse
    private ProfileResponse mapToResponse(User user, Profile profile) {
        ProfileResponse response = new ProfileResponse();

        // From user
        response.setUserId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());

        // From profile
        response.setPhone(profile.getPhone());
        response.setGender(profile.getGender());
        response.setDateOfBirth(profile.getDateOfBirth());
        response.setCity(profile.getCity());
        response.setState(profile.getState());
        response.setCollege(profile.getCollege());
        response.setBranch(profile.getBranch());
        response.setYearOfStudy(profile.getYearOfStudy());
        response.setCgpa(profile.getCgpa());
        response.setPassingYear(profile.getPassingYear());
        response.setCareerGoal(profile.getCareerGoal());
        response.setSkills(profile.getSkills());
        response.setLinkedinUrl(profile.getLinkedinUrl());
        response.setGithubUrl(profile.getGithubUrl());
        response.setPortfolioUrl(profile.getPortfolioUrl());
        response.setProfileCompletion(profile.getProfileCompletion());
        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());

        return response;
    }

    private void syncProfileSkillsToUserSkills(Integer userId, String skillsString, String careerGoal) {
        if (skillsString == null) {
            return;
        }

        java.util.Set<String> newSkills = java.util.Arrays.stream(skillsString.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toSet());

        for (String skillName : newSkills) {
            Skill skill = skillRepository.findBySkillNameIgnoreCase(skillName)
                .orElseGet(() -> {
                    Skill newSkill = new Skill();
                    newSkill.setSkillName(skillName);
                    newSkill.setCategory(careerGoal != null ? careerGoal : "General");
                    return skillRepository.save(newSkill);
                });

            UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(userId.longValue(), skill.getId())
                .orElseGet(() -> {
                    UserSkill newUs = new UserSkill();
                    newUs.setUserId(userId.longValue());
                    newUs.setSkillId(skill.getId());
                    return newUs;
                });

            userSkill.setStatus("COMPLETED");
            userSkillRepository.save(userSkill);
        }

        List<UserSkill> existingUserSkills = userSkillRepository.findByUserId(userId.longValue());
        for (UserSkill us : existingUserSkills) {
            if ("COMPLETED".equalsIgnoreCase(us.getStatus())) {
                Skill skill = skillRepository.findById(us.getSkillId()).orElse(null);
                if (skill != null) {
                    boolean stillPresent = newSkills.stream()
                        .anyMatch(s -> s.equalsIgnoreCase(skill.getSkillName()));
                    if (!stillPresent) {
                        userSkillRepository.delete(us);
                    }
                }
            }
        }
    }
}















