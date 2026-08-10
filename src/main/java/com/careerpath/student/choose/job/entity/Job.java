package com.careerpath.student.choose.job.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;


@Table(name = "jobs", indexes = {
	@Index(name = "idx_company_name", columnList = "company_name"),
	@Index(name = "idx_location", columnList = "location"),
	@Index(name = "idx_source_api", columnList = "source_api"),
	@Index(name = "idx_fetched_at", columnList = "fetched_at"),
	@Index(name = "idx_expires_at", columnList = "expires_at"),
	@Index(name = "idx_is_active", columnList = "is_active")
})
@Entity
public class Job {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column
	private String companyName;
	
	private String role;
	
	@Column
	private String location;
	
	@Column(columnDefinition = "TEXT")
	private String description;
	
	@Column
	private String salary;
	
	@Column(length = 2048)
	private String applyLink;
	
	private String source;
	

	private String jobType;
	
	private LocalDateTime createdAt;

	@Column(name = "required_skills", columnDefinition = "TEXT")
	private String requiredSkills;

	@Column(name = "company_logo", columnDefinition = "TEXT")
	private String companyLogo;

	@Column(name = "experience")
	private String experience;

	@Column(name = "source_api")
	private String sourceApi;

	@Column(name = "external_job_id", length = 1000)
	private String externalJobId;

	@Column(name = "fetched_at")
	private LocalDateTime fetchedAt;

	@Column(name = "expires_at")
	private LocalDateTime expiresAt;

	@Column(name = "is_active")
	private Boolean isActive = true;

	@Column(name = "required_technologies", columnDefinition = "TEXT")
	private String requiredTechnologies;

	@Column(name = "experience_required")
	private String experienceRequired;

	@Column(name = "description_clean", columnDefinition = "TEXT")
	private String descriptionClean;

	@Column(name = "description_preview", length = 300)
	private String descriptionPreview;

	@Column(name = "country")
	private String country;

	@Column(name = "state")
	private String state;

	@Column(name = "city")
	private String city;

	@Column(name = "original_location")
	private String originalLocation;

	@Column(name = "remote_type")
	private String remoteType;

	@Column(name = "is_india_job")
	private Boolean isIndiaJob = false;

	@Column(name = "location_confidence")
	private String locationConfidence;


	


	public Job() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Job(Long id, String companyName, String role, String location, String description, String salary,
			String applyLink, String source, String jobType, LocalDateTime createdAt) {
		super();
		this.id = id;
		this.companyName = companyName;
		this.role = role;
		this.location = location;
		this.description = description;
		this.salary = salary;
		this.applyLink = applyLink;
		this.source = source;
		this.jobType = jobType;
		this.createdAt = createdAt;

	}

	public Job(Long id, String companyName, String role, String location, String description, String salary,
			String applyLink, String source, String jobType, LocalDateTime createdAt, String requiredSkills) {
		super();
		this.id = id;
		this.companyName = companyName;
		this.role = role;
		this.location = location;
		this.description = description;
		this.salary = salary;
		this.applyLink = applyLink;
		this.source = source;
		this.jobType = jobType;
		this.createdAt = createdAt;
		this.requiredSkills = requiredSkills;

	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getSalary() {
		return salary;
	}

	public void setSalary(String salary) {
		this.salary = salary;
	}

	public String getApplyLink() {
		return applyLink;
	}

	public void setApplyLink(String applyLink) {
		this.applyLink = applyLink;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;

	}

	

	public String getRequiredSkills() {
		return requiredSkills;
	}

	public void setRequiredSkills(String requiredSkills) {
		this.requiredSkills = requiredSkills;
	}

	

	public String getJobType() {
		return jobType;
	}

	public void setJobType(String jobType) {
		this.jobType = jobType;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getCompanyLogo() {
		return companyLogo;
	}

	public void setCompanyLogo(String companyLogo) {
		this.companyLogo = companyLogo;
	}

	public String getExperience() {
		return experience;
	}

	public void setExperience(String experience) {
		this.experience = experience;
	}

	public String getSourceApi() {
		return sourceApi;
	}

	public void setSourceApi(String sourceApi) {
		this.sourceApi = sourceApi;
	}

	public String getExternalJobId() {
		return externalJobId;
	}

	public void setExternalJobId(String externalJobId) {
		this.externalJobId = externalJobId;
	}

	public LocalDateTime getFetchedAt() {
		return fetchedAt;
	}

	public void setFetchedAt(LocalDateTime fetchedAt) {
		this.fetchedAt = fetchedAt;
	}

	public LocalDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}

	public boolean isActive() {
		return Boolean.TRUE.equals(isActive);
	}

	public void setActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public String getRequiredTechnologies() {
		return requiredTechnologies;
	}

	public void setRequiredTechnologies(String requiredTechnologies) {
		this.requiredTechnologies = requiredTechnologies;
	}

	public String getExperienceRequired() {
		return experienceRequired;
	}

	public void setExperienceRequired(String experienceRequired) {
		this.experienceRequired = experienceRequired;
	}

	public String getDescriptionClean() {
		return descriptionClean;
	}

	public void setDescriptionClean(String descriptionClean) {
		this.descriptionClean = descriptionClean;
	}

	public String getDescriptionPreview() {
		return descriptionPreview;
	}

	public void setDescriptionPreview(String descriptionPreview) {
		this.descriptionPreview = descriptionPreview;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getOriginalLocation() {
		return originalLocation;
	}

	public void setOriginalLocation(String originalLocation) {
		this.originalLocation = originalLocation;
	}

	public String getRemoteType() {
		return remoteType;
	}

	public void setRemoteType(String remoteType) {
		this.remoteType = remoteType;
	}

	public Boolean getIsIndiaJob() {
		return isIndiaJob;
	}

	public void setIsIndiaJob(Boolean isIndiaJob) {
		this.isIndiaJob = isIndiaJob;
	}

	public String getLocationConfidence() {
		return locationConfidence;
	}

	public void setLocationConfidence(String locationConfidence) {
		this.locationConfidence = locationConfidence;
	}

}
