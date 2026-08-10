package com.careerpath.student.choose.resource;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDTO {
    private Long id;
    private String title;
    private String description;
    private String careerTrack;
    private String topic;
    private ResourceType type;
    private String url;
    private String notes;
    private String duration;
    private DifficultyLevel difficulty;
    private Boolean isFree;
    private String platform;
    private Integer displayOrder;
}
