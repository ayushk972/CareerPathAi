package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "roadmap_projects")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoadmapProject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "career_track_id", nullable = false)
    @JsonIgnore
    private CareerTrack careerTrack;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Difficulty difficulty;

    @Column(name = "github_reference", length = 500)
    private String githubReference;

    @Column(name = "expected_duration", length = 100)
    private String expectedDuration;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "roadmap_project_requirements",
        joinColumns = @JoinColumn(name = "project_id"),
        inverseJoinColumns = @JoinColumn(name = "topic_id")
    )
    @Builder.Default
    private List<RoadmapTopic> requiredTopics = new ArrayList<>();
}
