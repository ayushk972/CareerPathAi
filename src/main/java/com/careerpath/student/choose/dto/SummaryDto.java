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
public class SummaryDto {
	
	private int skillsLearned;
	
	private int totalSkills;
	
	private int dsaSolved;
	
	private int placementScore;
	
	private int projectsBuilt;



	public int getSkillsLearned() {
		return skillsLearned;
	}

	public void setSkillsLearned(int skillsLearned) {
		this.skillsLearned = skillsLearned;
	}

	public int getTotalSkills() {
		return totalSkills;
	}

	public void setTotalSkills(int totalSkills) {
		this.totalSkills = totalSkills;
	}

	public int getDsaSolved() {
		return dsaSolved;
	}

	public void setDsaSolved(int dsaSolved) {
		this.dsaSolved = dsaSolved;
	}

	public int getPlacementScore() {
		return placementScore;
	}

	public void setPlacementScore(int placementScore) {
		this.placementScore = placementScore;
	}

	public int getProjectsBuilt() {
		return projectsBuilt;
	}

	public void setProjectsBuilt(int projectsBuilt) {
		this.projectsBuilt = projectsBuilt;
	}
	

	

	
}
