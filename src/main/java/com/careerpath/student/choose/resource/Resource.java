package com.careerpath.student.choose.resource;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

@Entity

@Table(name = "resources")
@Data
public class Resource {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//Basic info
	@Column(nullable = false)
	private String title;
	
	@Column(length = 2000)
	private String description;
	
	 // Career track this resource belongs to
    // e.g. "Java Full Stack", "Python Full Stack", "DevOps"
    private String careerTrack;
	
	//Phase / topic inside the track
	//eg. "Backend" "Frontend"
	private String topic;
	
	@Enumerated(EnumType.STRING)
	private ResourceType type; // Video Article Project Book etc
	
	// Main link: YT video, Article url, course url etc.
	private String url;
	
	//for future notes written by admin (mark down support
	@Column(columnDefinition = "TEXT")
	private String notes;
	
	// Duration display eg. 4 hrs, 2 weeks
	private String duration;
	
	//Difficulty level
	@Enumerated(EnumType.STRING)
	private DifficultyLevel difficulty;
	
	// Is this free or paid?
    private Boolean isFree;
	
	//Platform eg. YT Udemy
	private String platform;
	
	private Integer displayOrder;
	
	private LocalDateTime createdAt;
	
	private LocalDateTime updatedAt;
	
	
	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
	}
	
	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
}
