package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "topic_dependencies",
    uniqueConstraints = @UniqueConstraint(columnNames = {"topic_id", "prerequisite_topic_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopicDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    @JsonIgnore
    private RoadmapTopic topic;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "prerequisite_topic_id", nullable = false)
    private RoadmapTopic prerequisiteTopic;
}
