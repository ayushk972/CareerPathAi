package com.careerpath.student.choose.skills.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import com.careerpath.student.choose.skills.dto.SkillDTO;
import com.careerpath.student.choose.skills.dto.UserSkillProgressDTO;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.services.SkillService;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    @Autowired
    private SkillService skillService;

    @PostMapping
    public SkillDTO addSkill(@RequestBody SkillDTO dto) {
        Skill skill = Skill.builder()
                .skillName(dto.getSkillName())
                .category(dto.getCategory())
                .build();
        Skill saved = skillService.addSkill(skill);
        return convertToDto(saved);
    }

    @GetMapping
    public List<SkillDTO> getAllSkills() {
        return skillService.getAllSkills().stream()
                .map(this::convertToDto)
                .toList();
    }

    @GetMapping("/my-skills")
    public ResponseEntity<List<UserSkillProgressDTO>> getMySkills() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(skillService.getMySkills(email));
    }

    private SkillDTO convertToDto(Skill skill) {
        return SkillDTO.builder()
                .id(skill.getId())
                .skillName(skill.getSkillName())
                .category(skill.getCategory())
                .careerTrackIds(skill.getCareerTracks() != null ? 
                        skill.getCareerTracks().stream().map(track -> track.getId()).toList() : 
                        List.of())
                .build();
    }
}