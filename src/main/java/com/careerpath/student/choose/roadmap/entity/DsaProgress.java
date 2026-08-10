package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "dsa_progress")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DsaProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "easy_count")
    @Builder.Default
    private Integer easyCount = 0;

    @Column(name = "medium_count")
    @Builder.Default
    private Integer mediumCount = 0;

    @Column(name = "hard_count")
    @Builder.Default
    private Integer hardCount = 0;

    @Column(name = "streak")
    @Builder.Default
    private Integer streak = 0;
}
