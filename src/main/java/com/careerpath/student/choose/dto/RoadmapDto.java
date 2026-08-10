package com.careerpath.student.choose.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RoadmapDto {
	
	private String currentTrack;
	
	private int completedSteps;
	
	private int totalSteps;



	public String getCurrentTrack() {
		return currentTrack;
	}

	public void setCurrentTrack(String currentTrack) {
		this.currentTrack = currentTrack;
	}

	public int getCompletedSteps() {
		return completedSteps;
	}

	public void setCompletedSteps(int completedSteps) {
		this.completedSteps = completedSteps;
	}

	public int getTotalSteps() {
		return totalSteps;
	}

	public void setTotalSteps(int totalSteps) {
		this.totalSteps = totalSteps;
	}

	
	
	

	
}
