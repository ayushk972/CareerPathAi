package com.careerpath.student.choose.mentor.Service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.careerpath.student.choose.mentor.dto.MentorResponseDto;
import com.careerpath.student.choose.mentor.entity.MentorHistory;
import com.careerpath.student.choose.mentor.repository.MentorHistoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


@Service
public class AiMentorService {


@Value("${groq_api_key}")
private String apiKey;

@Autowired
private RestTemplate restTemplate;

@Autowired
private MentorHistoryRepository mentorHistoryRepository;

public MentorResponseDto askQuestion(Long userId, String question) {

    if (question == null || question.isBlank()) {
        throw new RuntimeException("Question cannot be empty");
    }

    String url = "https://api.groq.com/openai/v1/chat/completions";

    String prompt = """
            You are CareerPath AI Mentor.

            Answer like ChatGPT and an experienced mentor.

            Rules:

            - Give a direct answer first.
            - Explain clearly in simple English.
            - Use examples when useful.
            - For technical concepts explain:
              What it is,
              How it works,
              Why it is important.
            - For career questions provide practical guidance.
            - Include interview tips when relevant.
            - Keep answers engaging and easy to read.
            - Do not use markdown symbols such as ** or #.
            - Do not write unnecessary introductions.
            - Do not say "As an AI mentor".

            Student Question:
            %s
            """.formatted(question);

    prompt = prompt.replace("\"", "\\\"");
    prompt = prompt.replace("\n", "\\n");

    String requestBody = """
            {
              "model":"llama-3.3-70b-versatile",
              "messages":[
                {
                  "role":"user",
                  "content":"%s"
                }
              ],
              "temperature":0.7,
              "max_tokens":1200
            }
            """.formatted(prompt);

    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(apiKey);
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<String> entity =
            new HttpEntity<>(requestBody, headers);

    try {

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        url,
                        entity,
                        String.class);

        ObjectMapper mapper = new ObjectMapper();

        JsonNode root =
                mapper.readTree(response.getBody());

        String answer =
                root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

        answer = answer.replace("**", "");
        answer = answer.replace("#", "");
        answer = answer.replace("\n", " ");
        answer = answer.replace("\r", "");
        answer = answer.replaceAll("\\s+", " ");
        answer = answer.trim();

        MentorHistory history = new MentorHistory();

        history.setUserId(userId);
        history.setQuestion(question);
        history.setAnswer(answer);
        history.setCreatedAt(LocalDateTime.now());

        mentorHistoryRepository.save(history);

        return new MentorResponseDto(answer);

    } catch (Exception e) {

        e.printStackTrace();

        return new MentorResponseDto(
                "AI Service Error: " + e.getMessage()
        );
    }
}

public List<MentorHistory> getHistory(Long userId) {
	// TODO Auto-generated method stub
	return null;
}
}





	