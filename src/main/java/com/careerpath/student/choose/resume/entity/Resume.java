package com.careerpath.student.choose.resume.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "resumes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Resume {


	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String fileName;

    private String filePath;

    private String targetRole;

    @Column(columnDefinition = "TEXT")
    private String resumeText;

    private Integer atsScore;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    private String recommendedRole;

    @Column(columnDefinition = "TEXT")
    private String missingSkills;

    @Column(name = "present_skills", columnDefinition = "TEXT")
    private String presentSkills;

    private LocalDateTime uploadedAt;
}
