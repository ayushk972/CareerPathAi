package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_roadmap_progress",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "career_track_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRoadmapProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "career_track_id", nullable = false)
    private CareerTrack careerTrack;

    @Column(name = "overall_progress_percent")
    @Builder.Default
    private Double overallProgressPercent = 0.0;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "estimated_completion_date")
    private LocalDate estimatedCompletionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private RoadmapStatus status = RoadmapStatus.ACTIVE;

    @Column(name = "daily_study_hours")
    @Builder.Default
    private Integer dailyStudyHours = 2;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_visited_topic_id")
    private RoadmapTopic lastVisitedTopic;
}

