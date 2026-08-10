package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "assessments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", unique = true)
    private RoadmapTopic topic;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AssessmentType type;

    @Column(name = "passing_score")
    @Builder.Default
    private Integer passingScore = 70;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "questions_bank_json", columnDefinition = "TEXT")
    private String questionsBankJson;
}
