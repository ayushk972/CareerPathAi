package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "career_readiness_scores")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CareerReadinessScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Integer userId;

    @Column(name = "skill_score")
    @Builder.Default
    private Double skillScore = 0.0;

    @Column(name = "project_score")
    @Builder.Default
    private Double projectScore = 0.0;

    @Column(name = "dsa_score")
    @Builder.Default
    private Double dsaScore = 0.0;

    @Column(name = "resume_score")
    @Builder.Default
    private Double resumeScore = 0.0;

    @Column(name = "mock_interview_score")
    @Builder.Default
    private Double mockInterviewScore = 0.0;

    @Column(name = "total_score")
    @Builder.Default
    private Double totalScore = 0.0;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;
}
