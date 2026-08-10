package com.careerpath.student.choose.roadmap.dto;

public class RoadmapDTO {

    private String careerName;
    private String description;
    private Integer estimatedMonths;
    
    public RoadmapDTO(String careerName, String description, Integer estimatedMonths) {
		super();
		this.careerName = careerName;
		this.description = description;
		this.estimatedMonths = estimatedMonths;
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