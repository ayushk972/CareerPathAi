package com.careerpath.student.choose.roadmap.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "roadmaps")
public class Roadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column
    private String careerName;
    @Column
    private String description;
    @Column
    private Integer estimatedMonths;

    public Roadmap() {
    }
    
    

    public Roadmap(Long id, String careerName, String description, Integer estimatedMonths) {
		super();
		this.id = id;
		this.careerName = careerName;
		this.description = description;
		this.estimatedMonths = estimatedMonths;
	}



	public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCareerName() {
        return careerName;
    }

    public void setCareerName(String careerName) {
        this.careerName = careerName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEstimatedMonths() {
        return estimatedMonths;
    }

    public void setEstimatedMonths(Integer estimatedMonths) {
        this.estimatedMonths = estimatedMonths;
    }
}