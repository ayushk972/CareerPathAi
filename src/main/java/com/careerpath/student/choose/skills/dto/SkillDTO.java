package com.careerpath.student.choose.skills.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDTO {
    private Long id;
    private String skillName;
    private String category;
    private List<Long> careerTrackIds;
}
