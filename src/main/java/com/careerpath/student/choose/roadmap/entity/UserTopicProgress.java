package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_topic_progress",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "topic_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTopicProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "topic_id", nullable = false)
    private RoadmapTopic topic;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private TopicStatus status = TopicStatus.LOCKED;

    @Column(name = "assessment_passed")
    @Builder.Default
    private Boolean assessmentPassed = false;

    @Column(name = "assessment_score")
    private Integer assessmentScore;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}
