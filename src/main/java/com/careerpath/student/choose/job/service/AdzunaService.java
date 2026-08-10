package com.careerpath.student.choose.job.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AdzunaService {


    @Value("${adzuna_app_id}")
    private String appId;

    @Value("${adzuna_app_key}")
    private String appKey;

    private final RestTemplate restTemplate =
            new RestTemplate();

    public String searchJobs(String keyword, int page) {

        String url =
                "https://api.adzuna.com/v1/api/jobs/in/search/"
                + page
                + "?app_id=" + appId
                + "&app_key=" + appKey
                + "&what=" + keyword
                + "&content-type=application/json";

        return restTemplate.getForObject(
                url,
                String.class);
    }
}


	


