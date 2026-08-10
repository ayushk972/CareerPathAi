package com.careerpath.student.choose.resource;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import org.springframework.security.core.context.SecurityContextHolder;


import lombok.RequiredArgsConstructor;

import com.careerpath.student.choose.roadmap.repo.RoadmapTopicRepository;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ResourceController {
	
	private final ResourceService resourceService;
	private final RoadmapTopicRepository roadmapTopicRepository;
	
	//Student APIs
	@GetMapping("/my-resources")
	public ResponseEntity<List<ResourceDTO>> getMyResources() {
		String email = SecurityContextHolder.getContext().getAuthentication().getName();
		return ResponseEntity.ok(resourceService.getMyResources(email));
	}
	

	@GetMapping
	public ResponseEntity<List<Resource>> getAllResources() {
		return ResponseEntity.ok(resourceService.getAllResource());
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Resource> getById(@PathVariable String id) {
		return ResponseEntity.ok(resourceService.getByIdentifier(id));
	}
	
	@GetMapping("/tracks")
	public ResponseEntity<List<String>> getAllTracks() {
		return ResponseEntity.ok(resourceService.getAllCAreerTracks());
	}
	
	@GetMapping("/tracks/{track}/topics")
	public ResponseEntity<List<String>> getTopics(@PathVariable String track) {
		return ResponseEntity.ok(resourceService.getTopicsByTrack(track));
	}
	
	@GetMapping("/tracks/{track}")
	public ResponseEntity<List<Resource>> getByTrack(
			@PathVariable String track,
			@RequestParam(required = false) String topic,
			@RequestParam(required = false) ResourceType type) {
		
		if(topic != null) {
			return ResponseEntity.ok(
					resourceService.getByTrackAndTopic(track, topic));
		}
		
		if(type != null) {
			return ResponseEntity.ok(resourceService.getByTrackAndType(track, type));	
		}
		
		return ResponseEntity.ok(resourceService.getByCareerTrack(track));
	}
	
	// Admin APIs
	
	@PostMapping
	public ResponseEntity<Resource> create(@RequestBody ResourceRequestDTO dto) {
		return ResponseEntity.ok(resourceService.createResource(dto));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<Resource> update(@PathVariable Long id, @RequestBody ResourceRequestDTO dto) {
		return ResponseEntity.ok(resourceService.updateResource(id, dto));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
		resourceService.deleteResource(id);
		return ResponseEntity.ok(Map.of("message", "Resource deleted successfully"));
	}

	@GetMapping("/topic/{topicId}")
	public ResponseEntity<Map<String, Object>> getResourcesByTopicId(@PathVariable Long topicId) {
		com.careerpath.student.choose.roadmap.entity.RoadmapTopic topic = roadmapTopicRepository.findById(topicId)
				.orElseThrow(() -> new RuntimeException("Topic not found with id: " + topicId));
		
		String trackName = topic.getStage().getCareerTrack().getName();
		String topicName = topic.getTopicName();
		
		List<Resource> resources = resourceService.getByTrackAndTopic(trackName, topicName);
		
		return ResponseEntity.ok(Map.of(
			"topicId", topicId,
			"topicName", topicName,
			"resources", resources
		));
	}
}















