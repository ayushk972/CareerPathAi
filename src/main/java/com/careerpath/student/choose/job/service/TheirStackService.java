package com.careerpath.student.choose.job.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TheirStackService {

	@Value("${theirstack_api_key}")

    private String apiKey;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public String searchJobs(String keyword) {

        String url =
                "https://api.theirstack.com/v1/jobs/search";

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body =
                """
                {
                   "job_title_or": ["%s"],
                   "posted_at_max_age_days": 30,
                   "limit": 10
                }
                """.formatted(keyword);

        HttpEntity<String> entity =
                new HttpEntity<>(body, headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        entity,
                        String.class);

        return response.getBody();
    }
}
