package com.careerpath.student.choose.skills.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.careerpath.student.choose.skills.dto.UserSkillDTO;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.services.UserSkillService;

@RestController
@RequestMapping("/api/user-skills")
public class UserSkillController {

    @Autowired
    private UserSkillService userSkillService;

    @PostMapping
    public UserSkillDTO addUserSkill(@RequestBody UserSkillDTO dto) {
        UserSkill userSkill = UserSkill.builder()
                .userId(dto.getUserId())
                .skillId(dto.getSkillId())
                .status(dto.getStatus())
                .build();
        UserSkill saved = userSkillService.addUserSkill(userSkill);
        return convertToDto(saved);
    }
    
    @GetMapping("/user/{userId}")
    public List<UserSkillDTO> getUserSkillsByUserId(@PathVariable Long userId) {
        return userSkillService.getUserSkillsByUserId(userId).stream()
                .map(this::convertToDto)
                .toList();
    }

    @GetMapping
    public List<UserSkillDTO> getAllUserSkills() {
        return userSkillService.getAllUserSkills().stream()
                .map(this::convertToDto)
                .toList();
    }
    
    @PutMapping("/{id}/status")
    public UserSkillDTO updateStatus(@PathVariable Long id, @RequestParam String status) {
        UserSkill updated = userSkillService.updateStatus(id, status);
        return convertToDto(updated);
    }

    private UserSkillDTO convertToDto(UserSkill userSkill) {
        return UserSkillDTO.builder()
                .id(userSkill.getId())
                .userId(userSkill.getUserId())
                .skillId(userSkill.getSkillId())
                .status(userSkill.getStatus())
                .build();
    }
}