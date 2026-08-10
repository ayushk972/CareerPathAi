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
public class DashboardResponseDto {
	
	private SummaryDto summery;
	
	private PlacementReadinessDto placementReadiness;
	
	private RoadmapDto roadmap;
	
	private DsaProgressDto dsaProgress;



	public SummaryDto getSummery() {
		return summery;
	}

	public void setSummery(SummaryDto summery) {
		this.summery = summery;
	}

	public PlacementReadinessDto getPlacementReadiness() {
		return placementReadiness;
	}

	public void setPlacementReadiness(PlacementReadinessDto placementReadiness) {
		this.placementReadiness = placementReadiness;
	}

	public RoadmapDto getRoadmap() {
		return roadmap;
	}

	public void setRoadmap(RoadmapDto roadmap) {
		this.roadmap = roadmap;
	}

	public DsaProgressDto getDsaProgress() {
		return dsaProgress;
	}

	public void setDsaProgress(DsaProgressDto dsaProgress) {
		this.dsaProgress = dsaProgress;
	}

	

	
	
	
	
}
