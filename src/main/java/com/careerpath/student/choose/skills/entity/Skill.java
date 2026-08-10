package com.careerpath.student.choose.skills.entity;

import com.careerpath.student.choose.roadmap.entity.CareerTrack;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "skills")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "skill_name")
    private String skillName;

    @Column
    private String category;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "career_track_skills",
        joinColumns = @JoinColumn(name = "skill_id"),
        inverseJoinColumns = @JoinColumn(name = "career_track_id")
    )
    @Builder.Default
    private List<CareerTrack> careerTracks = new ArrayList<>();

    public Skill(Long id, String skillName, String category) {
        this.id = id;
        this.skillName = skillName;
        this.category = category;
        this.careerTracks = new ArrayList<>();
    }
}
