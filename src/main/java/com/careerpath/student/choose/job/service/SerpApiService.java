package com.careerpath.student.choose.job.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class SerpApiService {

	@Value("${serp_api_key}")
    private String apiKey;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public String searchFromSerp(String keyword) {

        String url =
                "https://serpapi.com/search.json"
                + "?engine=google_jobs"
                + "&q=" + keyword
                + "&api_key=" + apiKey;

        return restTemplate.getForObject(
                url,
                String.class);
    }
}

	