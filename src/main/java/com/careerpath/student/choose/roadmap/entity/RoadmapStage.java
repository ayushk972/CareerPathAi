package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "roadmap_stages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoadmapStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "career_track_id", nullable = false)
    @JsonIgnore
    private CareerTrack careerTrack;

    @Column(name = "stage_name", nullable = false, length = 100)
    private String stageName;

    @Column(name = "stage_order", nullable = false)
    private Integer stageOrder;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<RoadmapTopic> topics = new ArrayList<>();
}
