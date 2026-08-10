package com.careerpath.student.choose.resource;

import java.util.List;

import java.util.Collections;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import com.careerpath.student.choose.user.UserRepository;
import com.careerpath.student.choose.user.User;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResourceService {

	private final ResourceRepository resourceRepository;

	private final UserRepository userRepository;

	// Get student's personalized resources
	public List<ResourceDTO> getMyResources(String email) {
		User user = userRepository.findByEmail(email)
			.orElseThrow(() -> new RuntimeException("User not found"));

		String careerGoal = user.getCareerGoal();
		if (careerGoal == null || careerGoal.trim().isEmpty()) {
			return Collections.emptyList();
		}

		List<Resource> resources = resourceRepository.findByCareerTrackOrderByDisplayOrderAsc(careerGoal);

		return resources.stream()
			.map(this::convertToDto)
			.collect(Collectors.toList());
	}

	private ResourceDTO convertToDto(Resource r) {
		return ResourceDTO.builder()
			.id(r.getId())
			.title(r.getTitle())
			.description(r.getDescription())
			.careerTrack(r.getCareerTrack())
			.topic(r.getTopic())
			.type(r.getType())
			.url(r.getUrl())
			.notes(r.getNotes())
			.duration(r.getDuration())
			.difficulty(r.getDifficulty())
			.isFree(r.getIsFree())
			.platform(r.getPlatform())
			.displayOrder(r.getDisplayOrder())
			.build();
	}

	
	// Create
	public Resource createResource(ResourceRequestDTO dto) {
		Resource resource = new Resource();
		mapDtoToEntity(dto, resource);
		return resourceRepository.save(resource);
	}
	
	//Get All
	public List<Resource> getAllResource() {
		return resourceRepository.findAll();
	}
	
	//Get by Career track
	public List<Resource> getByCareerTrack(String careerTrack) {
		return resourceRepository.findByCareerTrackOrderByDisplayOrderAsc(careerTrack);
	}
	
	//Get by track + topic
	public List<Resource> getByTrackAndTopic(String careerTrack, String topic) {
		return resourceRepository.findByCareerTrackAndTopicOrderByDisplayOrderAsc(careerTrack, topic);
	}
	
	//Get By track + type
	public List<Resource> getByTrackAndType(String careerTrack, ResourceType type) {
		return resourceRepository.findByCareerTrackAndTypeOrderByDisplayOrderAsc(careerTrack, type);
	}
	
	//Get single resource (for notes + video page)
	public Resource getById(Long id) {
		return resourceRepository.findById(id).orElseThrow(() -> new RuntimeException("Resource not found with id: " + id));
	}
	
	//get all career tracks
	public List<String> getAllCAreerTracks() {
		return resourceRepository.findAllCareerTracks();
	}
	
	//get Topics for track
	public List<String> getTopicsByTrack(String careerTrack) {
		return resourceRepository.findTopicsByCareerTrack(careerTrack);
	}
	
	//update 
	public Resource updateResource(Long id, ResourceRequestDTO dto) {
		Resource resource = getById(id);
		mapDtoToEntity(dto, resource);
		return resourceRepository.save(resource);
	}
	
	//Delete
	public void deleteResource(Long id) {
		Resource resource = getById(id);
		resourceRepository.delete(resource);
	}
	
	
	
	

	private void mapDtoToEntity(ResourceRequestDTO dto, Resource resource) {
		if (dto.getTitle() != null)
            resource.setTitle(dto.getTitle());
        if (dto.getDescription() != null)
            resource.setDescription(dto.getDescription());
        if (dto.getCareerTrack() != null)
            resource.setCareerTrack(dto.getCareerTrack());
        if (dto.getTopic() != null)
            resource.setTopic(dto.getTopic());
        if (dto.getType() != null)
            resource.setType(dto.getType());
        if (dto.getUrl() != null)
            resource.setUrl(dto.getUrl());
        if (dto.getNotes() != null)
            resource.setNotes(dto.getNotes());
        if (dto.getDuration() != null)
            resource.setDuration(dto.getDuration());
        if (dto.getDifficulty() != null)
            resource.setDifficulty(dto.getDifficulty());
        if (dto.getIsFree() != null)
            resource.setIsFree(dto.getIsFree());
        if (dto.getPlatform() != null)
            resource.setPlatform(dto.getPlatform());
        if (dto.getDisplayOrder() != null)
            resource.setDisplayOrder(dto.getDisplayOrder());
		
	}

	public Resource getByIdentifier(String identifier) {
		try {
			Long id = Long.parseLong(identifier);
			return getById(id);
		} catch (NumberFormatException e) {
			String slug = slugify(identifier);
			return resourceRepository.findAll().stream()
				.filter(r -> slugify(r.getTitle()).equals(slug) || slugify(r.getTopic()).equals(slug))
				.findFirst()
				.orElseThrow(() -> new RuntimeException("Resource not found with slug: " + identifier));
		}
	}

	private String slugify(String text) {
		if (text == null) return "";
		return text.toLowerCase()
			.replaceAll("[^a-z0-9\\s-]", "")
			.replaceAll("[\\s-]+", "-")
			.trim();
	}
}













