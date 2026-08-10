package com.careerpath.student.choose.skills.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSkillProgressDTO {
    private Long id;
    private String skillName;
    private String category;
    private Long userSkillId; // ID of UserSkill if tracked, null otherwise
    private String status; // UserSkill status (COMPLETED, IN_PROGRESS, NOT_STARTED), null otherwise
}
