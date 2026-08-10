package com.careerpath.student.choose.job.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpath.student.choose.job.entity.WalkInPoster;
import com.careerpath.student.choose.job.service.WalkInService;


@RestController
@RequestMapping("/api/walkins")
public class WalkInController {

	    @Autowired
	    private WalkInService walkInService;

	    @GetMapping
	    public List<WalkInPoster> getAllWalkIns() {
	        return walkInService.getAllWalkIns();
	    }

	    @GetMapping("/{id}")
	    public WalkInPoster getWalkInById(@PathVariable Long id) {
	        return walkInService.getWalkInById(id);
	}
}
