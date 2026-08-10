package com.careerpath.student.choose.resource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long>{
	
	//get all resource for a career track
	List<Resource> findByCareerTrackOrderByDisplayOrderAsc(String careerTrack);
	
	//Get by type (eg. only videos)

	List<Resource> findByCareerTrackAndTypeOrderByDisplayOrderAsc(String careerTrack, ResourceType type);

	
	
	// Get resources for a specific topic inside a track
    List<Resource> findByCareerTrackAndTopicOrderByDisplayOrderAsc(
        String careerTrack, String topic);
	
	//get free resource only
	List<Resource> findByCareerTrackAndIsFreeTrue(String careerTrack);
	
	// Get all distinct career tracks (for filter dropdown)
    @Query(
        "SELECT DISTINCT r.careerTrack FROM Resource r ORDER BY r.careerTrack")
    List<String> findAllCareerTracks();

    // Get all distinct topics for a career track
    @org.springframework.data.jpa.repository.Query(
        "SELECT DISTINCT r.topic FROM Resource r WHERE r.careerTrack = :track ORDER BY r.topic")
    List<String> findTopicsByCareerTrack(
        @Param("track") String track);

    boolean existsByTitleAndCareerTrackAndTopic(String title, String careerTrack, String topic);
}
