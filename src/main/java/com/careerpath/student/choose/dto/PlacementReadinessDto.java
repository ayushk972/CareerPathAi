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
public class PlacementReadinessDto {
	
	private int overallScore;
	
	private int javaScore;
	
	private int dsaScore;
	
	private int sqlScore;
	
	private int sringBootScore;
	
	private int systemDesignScore;
	
	private int aptituteScore;



	public int getOverallScore() {
		return overallScore;
	}

	public void setOverallScore(int overallScore) {
		this.overallScore = overallScore;
	}

	public int getJavaScore() {
		return javaScore;
	}

	public void setJavaScore(int javaScore) {
		this.javaScore = javaScore;
	}

	public int getDsaScore() {
		return dsaScore;
	}

	public void setDsaScore(int dsaScore) {
		this.dsaScore = dsaScore;
	}

	public int getSqlScore() {
		return sqlScore;
	}

	public void setSqlScore(int sqlScore) {
		this.sqlScore = sqlScore;
	}

	public int getSringBootScore() {
		return sringBootScore;
	}

	public void setSringBootScore(int sringBootScore) {
		this.sringBootScore = sringBootScore;
	}

	public int getSystemDesignScore() {
		return systemDesignScore;
	}

	public void setSystemDesignScore(int systemDesignScore) {
		this.systemDesignScore = systemDesignScore;
	}

	public int getAptituteScore() {
		return aptituteScore;
	}

	public void setAptituteScore(int aptituteScore) {
		this.aptituteScore = aptituteScore;
	}

	
	

	
}
