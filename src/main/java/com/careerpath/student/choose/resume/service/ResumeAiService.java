package com.careerpath.student.choose.resume.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ResumeAiService {
	
	@Value("${groq_api_key}")
    private String apiKey;

    @Autowired
    private RestTemplate restTemplate;

    public String analyzeResume(
            String resumeText,
            String targetRole) {

        String url =
                "https://api.groq.com/openai/v1/chat/completions";

        String prompt = """
                You are an ATS Resume Analyzer.

                Target Role:
                %s

                Analyze the resume and provide:

                ATS Score

                Strengths

                Missing Skills

                Suggested Improvements

                Recommended Role

                Resume:

                %s
                """
                .formatted(targetRole, resumeText);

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
                  ]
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

            ObjectMapper mapper =
                    new ObjectMapper();

            JsonNode root =
                    mapper.readTree(response.getBody());

            return root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();

        } catch (Exception e) {

            return "AI Analysis Failed: "
                    + e.getMessage();
        }
    }
}
