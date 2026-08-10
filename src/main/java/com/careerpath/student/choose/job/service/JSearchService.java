package com.careerpath.student.choose.job.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class JSearchService {


	@Value("${rapid_api_key}")
    private String apiKey;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public String searchJobs(String query) {

        String url =
                "https://jsearch.p.rapidapi.com/search?query="
                + query
                + "&page=1&num_pages=1";

        HttpHeaders headers = new HttpHeaders();

        headers.set("Content-Type", "application/json");
        headers.set("x-rapidapi-key", apiKey);
        headers.set("x-rapidapi-host",
                "jsearch.p.rapidapi.com");

        HttpEntity<String> entity =
                new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        String.class);

        return response.getBody();
    }
}

