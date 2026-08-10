package com.careerpath.student.choose.mentor.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpath.student.choose.mentor.Service.AiMentorService;
import com.careerpath.student.choose.mentor.dto.MentorRequestDto;
import com.careerpath.student.choose.mentor.dto.MentorResponseDto;
import com.careerpath.student.choose.mentor.entity.MentorHistory;

@RestController
@RequestMapping("/api/mentor")
public class AiMentorController {
	

    @Autowired
    private AiMentorService aiMentorService;

    @PostMapping("/ask")
    public MentorResponseDto askQuestion(
            @RequestBody MentorRequestDto request) {

        return aiMentorService.askQuestion(request.getUserId(), request.getQuestion());
    }

    @GetMapping("/history/{userId}")
    public List<MentorHistory> getHistory(@PathVariable Long userId) {

        return aiMentorService.getHistory(userId);
    }
}
