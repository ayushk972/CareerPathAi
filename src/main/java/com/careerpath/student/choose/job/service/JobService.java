package com.careerpath.student.choose.job.service;

import java.time.LocalDateTime;
import com.careerpath.student.choose.job.repository.SavedJobRepository;
import com.careerpath.student.choose.job.entity.SavedJob;
import com.careerpath.student.choose.job.util.SkillNormalizer;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;
import java.util.HashSet;
import java.net.URI;
import java.net.URL;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.careerpath.student.choose.job.dto.CreateJobRequest;
import com.careerpath.student.choose.job.dto.JobDTO;
import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.repository.JobRepository;
import com.careerpath.student.choose.roadmap.repo.CareerTrackRepository;
import com.careerpath.student.choose.roadmap.repo.UserRoadmapProgressRepository;
import com.careerpath.student.choose.notification.NotificationService;
import com.careerpath.student.choose.notification.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

@Service
public class JobService {

    @Autowired
    private JobRepository jobrepository;

    @Autowired
    private SavedJobRepository savedJobRepository;

    @Autowired
    private CareerTrackRepository careerTrackRepository;

    @Autowired
    private UserRoadmapProgressRepository userRoadmapProgressRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private AdzunaService adzunaService;

    @Autowired
    private JSearchService jSearchService;

    @Autowired
    private SerpApiService serpApiService;

    @Autowired
    private TheirStackService theirStackService;

    public List<Job> getAllJobs() {
        cleanupFakeJobs();
        return jobrepository.findAll();
    }

    public Page<Job> getFilteredJobs(
            String search, String location, String experienceRequired, String technologies,
            Pageable pageable) {
        
        return jobrepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Only active jobs (isActive = true)
            predicates.add(cb.isTrue(root.get("isActive")));

            // 2. Only India-based jobs
            predicates.add(cb.isTrue(root.get("isIndiaJob")));

            // 2. Search parameter (matches title/role, company, or description)
            if (search != null && !search.trim().isEmpty()) {
                String likePattern = "%" + search.trim().toLowerCase() + "%";
                Predicate roleLike = cb.like(cb.lower(root.get("role")), likePattern);
                Predicate companyLike = cb.like(cb.lower(root.get("companyName")), likePattern);
                Predicate descLike = cb.like(cb.lower(root.get("description")), likePattern);
                predicates.add(cb.or(roleLike, companyLike, descLike));
            }

            // 3. Location parameter (case-insensitive containing)
            if (location != null && !location.trim().isEmpty()) {
                String likePattern = "%" + location.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), likePattern));
            }

            // 4. ExperienceRequired parameter (case-insensitive matches, using the experience field)
            if (experienceRequired != null && !experienceRequired.trim().isEmpty() && !experienceRequired.equalsIgnoreCase("Any")) {
                predicates.add(cb.equal(cb.lower(root.get("experience")), experienceRequired.trim().toLowerCase()));
            }

            // 5. Technologies parameter (comma-separated, match any)
            if (technologies != null && !technologies.trim().isEmpty()) {
                String[] techArray = technologies.split(",");
                List<Predicate> techPredicates = new ArrayList<>();
                for (String tech : techArray) {
                    String cleanTech = tech.trim().toLowerCase();
                    if (!cleanTech.isEmpty()) {
                        String likePattern = "%" + cleanTech + "%";
                        techPredicates.add(cb.like(cb.lower(root.get("requiredTechnologies")), likePattern));
                    }
                }
                if (!techPredicates.isEmpty()) {
                    predicates.add(cb.or(techPredicates.toArray(new Predicate[0])));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);
    }

    public Job getJobById(Long id) {
        return jobrepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    public List<Job> getJobsByCompany(String companyName) {
        return jobrepository.findByCompanyNameContaining(companyName);
    }

    public List<Job> getJobByRole(String role) {
        return jobrepository.findByRoleContaining(role);
    }

    public List<Job> findByLocation(String location) {
        return jobrepository.findByLocationContaining(location);
    }

    public List<Job> searchJobs(String role, String location) {
        return jobrepository.findByRoleContainingAndLocationContaining(role, location);
    }

    @Transactional
    public JobDTO createJob(CreateJobRequest request) {
        Job job = new Job();
        job.setCompanyName(request.getCompanyName());
        job.setRole(request.getRole());
        job.setLocation(request.getLocation());
        job.setDescription(request.getDescription());
        job.setSalary(formatSalary(request.getSalary(), "", request.getLocation()));
        job.setApplyLink(request.getApplyLink());
        job.setSource(request.getSource());
        job.setJobType(request.getJobType());
        job.setRequiredSkills(request.getRequiredSkills());
        job.setCompanyLogo(request.getCompanyLogo());
        job.setExperience(request.getExperience());
        job.setCreatedAt(LocalDateTime.now());
        job.setSourceApi("MANUAL");
        job.setFetchedAt(LocalDateTime.now());
        job.setActive(true);

        Job savedJob = jobrepository.save(sanitizeJob(job));

        // Find matching career tracks and notify users
        List<com.careerpath.student.choose.roadmap.entity.CareerTrack> tracks = careerTrackRepository.findAll();
        for (com.careerpath.student.choose.roadmap.entity.CareerTrack track : tracks) {
            if (matchesTrack(savedJob.getRole(), track.getName())) {
                List<com.careerpath.student.choose.roadmap.entity.UserRoadmapProgress> progressList = 
                    userRoadmapProgressRepository.findByCareerTrackId(track.getId());
                for (com.careerpath.student.choose.roadmap.entity.UserRoadmapProgress progress : progressList) {
                    notificationService.createNotification(
                        progress.getUserId(),
                        "New Job Matching Your Career Track! 💼",
                        String.format("A new job for '%s' has been posted by %s in %s. Check it out!", 
                            savedJob.getRole(), savedJob.getCompanyName(), savedJob.getLocation()),
                        NotificationType.NEW_JOB_POSTED
                    );
                }
            }
        }

        return mapToDTO(savedJob);
    }

    // --- External APIs Sync & Parsing Logic ---

    public void syncJobsFromAllApis(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return;
        }

        System.out.println("Starting job sync for keyword: " + keyword);
        ExecutorService executor = Executors.newFixedThreadPool(4);

        CompletableFuture<List<Job>> adzunaFuture = CompletableFuture.supplyAsync(() -> {
            try {
                String raw = adzunaService.searchJobs(keyword, 1);
                return parseAdzunaResponse(raw);
            } catch (Exception e) {
                System.err.println("Adzuna API query failed: " + e.getMessage());
                return Collections.emptyList();
            }
        }, executor);

        CompletableFuture<List<Job>> jsearchFuture = CompletableFuture.supplyAsync(() -> {
            try {
                String raw = jSearchService.searchJobs(keyword);
                return parseJSearchResponse(raw);
            } catch (Exception e) {
                System.err.println("JSearch API query failed: " + e.getMessage());
                return Collections.emptyList();
            }
        }, executor);

        CompletableFuture<List<Job>> serpFuture = CompletableFuture.supplyAsync(() -> {
            try {
                String raw = serpApiService.searchFromSerp(keyword);
                return parseSerpApiResponse(raw);
            } catch (Exception e) {
                System.err.println("SerpApi API query failed: " + e.getMessage());
                return Collections.emptyList();
            }
        }, executor);

        CompletableFuture<List<Job>> theirstackFuture = CompletableFuture.supplyAsync(() -> {
            try {
                String raw = theirStackService.searchJobs(keyword);
                return parseTheirStackResponse(raw);
            } catch (Exception e) {
                System.err.println("TheirStack API query failed: " + e.getMessage());
                return Collections.emptyList();
            }
        }, executor);

        try {
            CompletableFuture.allOf(adzunaFuture, jsearchFuture, serpFuture, theirstackFuture)
                    .get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.err.println("Some job API sync futures timed out: " + e.getMessage());
        }

        List<Job> allFetched = new ArrayList<>();
        try { allFetched.addAll(adzunaFuture.getNow(Collections.emptyList())); } catch (Exception e) {}
        try { allFetched.addAll(jsearchFuture.getNow(Collections.emptyList())); } catch (Exception e) {}
        try { allFetched.addAll(serpFuture.getNow(Collections.emptyList())); } catch (Exception e) {}
        try { allFetched.addAll(theirstackFuture.getNow(Collections.emptyList())); } catch (Exception e) {}

        executor.shutdown();

        List<Job> validUniqueJobs = deduplicateJobs(allFetched);
        validUniqueJobs = validUniqueJobs.stream().map(this::sanitizeJob).collect(Collectors.toList());
        System.out.println("Saving " + validUniqueJobs.size() + " unique valid jobs for keyword: " + keyword);
        if (!validUniqueJobs.isEmpty()) {
            jobrepository.saveAll(validUniqueJobs);
        }
    }

    List<Job> parseAdzunaResponse(String rawJson) {
        List<Job> jobs = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawJson);
            JsonNode results = root.path("results");
            if (results.isArray()) {
                for (JsonNode node : results) {
                    String title = node.path("title").asText();
                    String company = node.path("company").path("display_name").asText();
                    String location = node.path("location").path("display_name").asText();
                    String description = node.path("description").asText();
                    String applyUrl = node.path("redirect_url").asText();

                    String salary = "";
                    if (node.has("salary_min") && node.has("salary_max")) {
                        salary = node.path("salary_min").asInt() + " - " + node.path("salary_max").asInt();
                    } else if (node.has("salary_min")) {
                        salary = String.valueOf(node.path("salary_min").asInt());
                    }

                    Job job = new Job();
                    job.setRole(title);
                    job.setCompanyName(company);
                    job.setLocation(location);
                    job.setDescription(description);
                    job.setApplyLink(applyUrl);
                    job.setSalary(formatSalary(salary, "", location));
                    job.setSource("Adzuna");
                    job.setSourceApi("ADZUNA");
                    job.setExternalJobId(node.path("id").asText(""));
                    job.setJobType("Full-time");
                    job.setCompanyLogo("");
                    job.setExperience(extractExperienceFromText(description));
                    job.setCreatedAt(LocalDateTime.now());
                    job.setCountry("India");
                    jobs.add(job);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Adzuna response: " + e.getMessage());
        }
        return jobs;
    }

    List<Job> parseJSearchResponse(String rawJson) {
        List<Job> jobs = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawJson);
            JsonNode data = root.path("data");
            if (data.isArray()) {
                for (JsonNode node : data) {
                    String title = node.path("job_title").asText();
                    String company = node.path("employer_name").asText();
                    String city = node.path("job_city").asText("");
                    String state = node.path("job_state").asText("");
                    String country = node.path("job_country").asText("");
                    String location = city;
                    if (!state.isEmpty()) location += ", " + state;
                    if (!country.isEmpty()) location += ", " + country;
                    if (location.trim().isEmpty()) {
                        location = node.path("job_location").asText("Remote");
                    }

                    String description = node.path("job_description").asText();
                    String applyUrl = node.path("job_apply_link").asText();

                    String salary = "";
                    if (node.has("job_min_salary") && node.has("job_max_salary") && !node.path("job_min_salary").isNull()) {
                        salary = node.path("job_min_salary").asInt() + " - " + node.path("job_max_salary").asInt();
                    }

                    Job job = new Job();
                    job.setRole(title);
                    job.setCompanyName(company);
                    job.setLocation(location);
                    job.setDescription(description);
                    job.setApplyLink(applyUrl);
                    
                    String currency = node.path("job_salary_currency").asText("");
                    job.setSalary(formatSalary(salary, currency, location));
                    
                    job.setSource(node.path("job_publisher").asText("JSearch"));
                    job.setSourceApi("JSEARCH");
                    job.setExternalJobId(node.path("job_id").asText(""));
                    job.setJobType(node.path("job_employment_type").asText("Full-time"));
                    job.setCompanyLogo(node.path("employer_logo").asText(""));
                    
                    JsonNode expNode = node.path("job_required_experience");
                    if (expNode.has("required_experience_in_months") && !expNode.path("required_experience_in_months").isNull()) {
                        int months = expNode.path("required_experience_in_months").asInt();
                        job.setExperience(monthsToExperienceLabel(months));
                    } else {
                        job.setExperience(extractExperienceFromText(description));
                    }
                    
                    job.setCreatedAt(LocalDateTime.now());
                    job.setCity(city);
                    job.setState(state);
                    job.setCountry(country);
                    jobs.add(job);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse JSearch response: " + e.getMessage());
        }
        return jobs;
    }

    List<Job> parseSerpApiResponse(String rawJson) {
        List<Job> jobs = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawJson);
            JsonNode results = root.path("jobs_results");
            if (results.isArray()) {
                for (JsonNode node : results) {
                    String title = node.path("title").asText();
                    String company = node.path("company_name").asText();
                    String location = node.path("location").asText();
                    String description = node.path("description").asText();

                    String applyUrl = "";
                    JsonNode applyOptions = node.path("apply_options");
                    if (applyOptions.isArray() && applyOptions.size() > 0) {
                        applyUrl = applyOptions.get(0).path("link").asText();
                    }
                    if (applyUrl.isEmpty()) {
                        applyUrl = node.path("source_link").asText("");
                    }
                    if (applyUrl.isEmpty()) {
                        applyUrl = node.path("share_link").asText("");
                    }
                    Job job = new Job();
                    job.setRole(title);
                    job.setCompanyName(company);
                    job.setLocation(location);
                    job.setDescription(description);
                    job.setApplyLink(applyUrl);
                    job.setSalary(formatSalary("", "", location));
                    job.setSource(node.path("via").asText("Google Jobs"));
                    job.setSourceApi("SERPAPI");
                    job.setExternalJobId(node.path("job_id").asText(""));
                    job.setCompanyLogo(node.path("thumbnail").asText(""));
                    job.setExperience(extractExperienceFromText(description));
                    
                    String type = "Full-time";
                    JsonNode detected = node.path("detected_extensions");
                    if (detected.has("schedule_type")) {
                        type = detected.path("schedule_type").asText();
                    }
                    job.setJobType(type);
                    job.setCreatedAt(LocalDateTime.now());
                    jobs.add(job);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse SerpApi response: " + e.getMessage());
        }
        return jobs;
    }

    List<Job> parseTheirStackResponse(String rawJson) {
        List<Job> jobs = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(rawJson);
            JsonNode data = root.path("data");
            if (data.isArray()) {
                for (JsonNode node : data) {
                    String title = node.path("job_title").asText();
                    String company = node.path("company").asText();
                    String location = node.path("location").asText("");
                    if (location.isEmpty()) {
                        location = node.path("country").asText("Remote");
                    }
                    String description = node.path("description").asText();
                    String applyUrl = node.path("url").asText();
                    String salary = node.path("salary_string").asText("");
                    Job job = new Job();
                    job.setRole(title);
                    job.setCompanyName(company);
                    job.setLocation(location);
                    job.setDescription(description);
                    job.setApplyLink(applyUrl);
                    job.setSalary(formatSalary(salary, "", location));
                    job.setSource("TheirStack");
                    job.setSourceApi("THEIRSTACK");
                    job.setExternalJobId(node.path("id").asText(""));
                    
                    String logo = node.has("logo_url") ? node.path("logo_url").asText("") : (node.has("logo") ? node.path("logo").asText("") : "");
                    job.setCompanyLogo(logo);
                    
                    String exp = node.path("experience").asText("");
                    if (!exp.isEmpty()) {
                        job.setExperience(mapStringToExperience(exp));
                    } else {
                        job.setExperience(extractExperienceFromText(description));
                    }
 
                     String type = "Full-time";
                     JsonNode employmentStatuses = node.path("employment_statuses");
                     if (employmentStatuses.isArray() && employmentStatuses.size() > 0) {
                         type = employmentStatuses.get(0).asText();
                     }
                     job.setJobType(type);
                     job.setCreatedAt(LocalDateTime.now());
                     job.setCountry(node.path("country").asText(""));
                     jobs.add(job);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse TheirStack response: " + e.getMessage());
        }
        return jobs;
    }

    public boolean isValidJob(Job job) {
        if (job == null) return false;
        if (job.getRole() == null || job.getRole().trim().isEmpty()) return false;
        if (job.getCompanyName() == null || job.getCompanyName().trim().isEmpty()) return false;
        if (job.getLocation() == null || job.getLocation().trim().isEmpty()) return false;
        if (job.getApplyLink() == null || job.getApplyLink().trim().isEmpty()) return false;
        return isValidApplyUrl(job.getApplyLink());
    }

    public boolean isValidApplyUrl(String urlStr) {
        if (urlStr == null || urlStr.trim().isEmpty()) {
            return false;
        }
        if (!urlStr.toLowerCase().startsWith("http://") && !urlStr.toLowerCase().startsWith("https://")) {
            return false;
        }
        try {
            URI uri = new URI(urlStr);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }
            String hostLower = host.toLowerCase();
            if (hostLower.endsWith(".jobs")) {
                return false;
            }

            // Verify domain resolution via DNS lookup
            try {
                InetAddress.getByName(host);
            } catch (java.net.UnknownHostException e) {
                return false;
            }

            // Optional connectivity check checking for dead links (404)
            try {
                URL url = uri.toURL();
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("HEAD");
                connection.setConnectTimeout(1500);
                connection.setReadTimeout(1500);
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
                int code = connection.getResponseCode();
                if (code == 404) {
                    return false;
                }
            } catch (Exception e) {
                // If HEAD fails, fall back to GET check
                try {
                    URL url = uri.toURL();
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(1500);
                    connection.setReadTimeout(1500);
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
                    int code = connection.getResponseCode();
                    if (code == 404) {
                        return false;
                    }
                } catch (Exception e2) {
                    // Allowed if DNS passes but HTTP gets blocked (e.g. anti-scraping 403)
                    return true;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private List<Job> deduplicateJobs(List<Job> jobs) {
        List<Job> uniqueJobs = new ArrayList<>();
        Set<String> seenLinks = new HashSet<>();
        Set<String> seenKeys = new HashSet<>();

        for (Job job : jobs) {
            if (!isValidJob(job)) {
                continue;
            }
            String link = job.getApplyLink().trim().toLowerCase();
            String key = (job.getCompanyName().trim() + "|" + job.getRole().trim() + "|" + job.getLocation().trim()).toLowerCase();

            if (seenLinks.contains(link) || seenKeys.contains(key)) {
                continue;
            }
            if (jobrepository.existsByApplyLink(job.getApplyLink())) {
                continue;
            }

            seenLinks.add(link);
            seenKeys.add(key);
            uniqueJobs.add(job);
        }
        return uniqueJobs;
    }

    public void cleanupFakeJobs() {
        List<Job> allJobs = jobrepository.findAll();
        List<Job> toDelete = new ArrayList<>();
        for (Job job : allJobs) {
            if (job.getApplyLink() != null && job.getApplyLink().toLowerCase().contains(".jobs/")) {
                toDelete.add(job);
            } else if (!isValidApplyUrl(job.getApplyLink())) {
                toDelete.add(job);
            }
        }
        if (!toDelete.isEmpty()) {
            System.out.println("Pruning " + toDelete.size() + " invalid/fake jobs from DB.");
            jobrepository.deleteAll(toDelete);
        }
    }

    Job sanitizeJob(Job job) {
        if (job == null) return null;
        job.setDescription(truncate(job.getDescription(), 60000));
        job.setRequiredSkills(truncate(job.getRequiredSkills(), 60000));
        job.setApplyLink(truncate(job.getApplyLink(), 2040));
        job.setCompanyName(truncate(job.getCompanyName(), 250));
        job.setRole(truncate(job.getRole(), 250));
        job.setLocation(truncate(job.getLocation(), 250));
        job.setSalary(truncate(job.getSalary(), 250));
        job.setSource(truncate(job.getSource(), 250));
        job.setJobType(truncate(job.getJobType(), 250));
        job.setCompanyLogo(truncate(job.getCompanyLogo(), 1000));
        job.setExperience(truncate(job.getExperience(), 250));
        return job;
    }

    private String truncate(String val, int maxLen) {
        if (val == null) return null;
        return val.length() > maxLen ? val.substring(0, maxLen) : val;
    }

    // --- End External APIs Sync & Parsing Logic ---

    private boolean matchesTrack(String role, String trackName) {
        if (role == null || trackName == null) {
            return false;
        }
        String roleLower = role.toLowerCase();
        String trackLower = trackName.toLowerCase();
        
        if (roleLower.contains(trackLower)) {
            return true;
        }
        
        if (trackName.equalsIgnoreCase("Java Full Stack")) {
            return roleLower.contains("java") && (roleLower.contains("full stack") || roleLower.contains("fullstack") || roleLower.contains("fs"));
        }
        if (trackName.equalsIgnoreCase("Python Full Stack")) {
            return roleLower.contains("python") && (roleLower.contains("full stack") || roleLower.contains("fullstack") || roleLower.contains("fs"));
        }
        if (trackName.equalsIgnoreCase("Frontend Developer")) {
            return roleLower.contains("frontend") || roleLower.contains("front-end") || roleLower.contains("react") || roleLower.contains("angular") || roleLower.contains("vue") || roleLower.contains("ui developer");
        }
        if (trackName.equalsIgnoreCase("Backend Developer")) {
            return roleLower.contains("backend") || roleLower.contains("back-end") || roleLower.contains("node") || roleLower.contains("express") || roleLower.contains("django") || (roleLower.contains("backend") && roleLower.contains("developer"));
        }
        if (trackName.equalsIgnoreCase("DevOps Engineer")) {
            return roleLower.contains("devops") || roleLower.contains("sre") || roleLower.contains("site reliability") || roleLower.contains("platform engineer");
        }
        if (trackName.equalsIgnoreCase("Data Scientist")) {
            return roleLower.contains("data scientist") || roleLower.contains("data science") || roleLower.contains("data analyst") || roleLower.contains("analytics");
        }
        if (trackName.equalsIgnoreCase("AI/ML Engineer")) {
            return roleLower.contains("ai/ml") || roleLower.contains("machine learning") || roleLower.contains("deep learning") || roleLower.contains("artificial intelligence") || roleLower.contains("computer vision") || roleLower.contains("nlp");
        }
        if (trackName.equalsIgnoreCase("Python with AI/ML")) {
            return roleLower.contains("python") && (roleLower.contains("ai") || roleLower.contains("ml") || roleLower.contains("machine learning") || roleLower.contains("deep learning") || roleLower.contains("artificial intelligence"));
        }
        if (trackName.equalsIgnoreCase("Android Developer")) {
            return roleLower.contains("android") || roleLower.contains("kotlin") || roleLower.contains("mobile developer");
        }
        if (trackName.equalsIgnoreCase("Flutter Developer")) {
            return roleLower.contains("flutter") || roleLower.contains("dart") || roleLower.contains("mobile developer");
        }
        if (trackName.equalsIgnoreCase("Cybersecurity Engineer")) {
            return roleLower.contains("cybersecurity") || roleLower.contains("cyber security") || roleLower.contains("security engineer") || roleLower.contains("penetration tester") || roleLower.contains("ethical hacker");
        }
        if (trackName.equalsIgnoreCase("Blockchain Developer")) {
            return roleLower.contains("blockchain") || roleLower.contains("solidity") || roleLower.contains("smart contract") || roleLower.contains("ethereum") || roleLower.contains("web3");
        }
        if (trackName.equalsIgnoreCase("Cloud Engineer")) {
            return roleLower.contains("cloud") || roleLower.contains("aws") || roleLower.contains("azure") || roleLower.contains("gcp") || roleLower.contains("kubernetes");
        }
        if (trackName.equalsIgnoreCase("Game Developer")) {
            return roleLower.contains("game") || roleLower.contains("unity") || roleLower.contains("unreal") || roleLower.contains("c# developer");
        }
        
        return false;
    }

    public JobDTO mapToDTO(Job job) {
        if (job == null) return null;
        return JobDTO.builder()
                .id(job.getId())
                .companyName(job.getCompanyName())
                .role(job.getRole())
                .location(job.getLocation())
                .description(job.getDescription())
                .salary(job.getSalary())
                .applyLink(job.getApplyLink())
                .source(job.getSource())
                .jobType(job.getJobType())
                .requiredSkills(job.getRequiredSkills())
                .companyLogo(job.getCompanyLogo())
                .experience(job.getExperience())
                .createdAt(job.getCreatedAt())
                .isActive(job.isActive())
                .descriptionClean(job.getDescriptionClean())
                .descriptionPreview(job.getDescriptionPreview())
                .requiredTechnologies(job.getRequiredTechnologies())
                .expired(!job.isActive())
                .country(job.getCountry())
                .state(job.getState())
                .city(job.getCity())
                .originalLocation(job.getOriginalLocation())
                .remoteType(job.getRemoteType())
                .isIndiaJob(job.getIsIndiaJob())
                .locationConfidence(job.getLocationConfidence())
                .build();
    }

    // --- Experience & Salary Formatting Helpers ---

    private String extractExperienceFromText(String desc) {
        if (desc == null || desc.isEmpty()) return "Not Specified";
        String lower = desc.toLowerCase();
        if (lower.contains("fresher") || lower.contains("0-1 year") || lower.contains("0-1 years") || 
            lower.contains("0 to 1 year") || lower.contains("0 to 1 years") || lower.contains("no experience") || 
            lower.contains("entry level")) {
            return "Fresher (0–1 Years)";
        }
        if (lower.contains("1-3 year") || lower.contains("1-3 years") || lower.contains("1 to 3 year") || 
            lower.contains("1 to 3 years") || lower.contains("2 years") || lower.contains("2 year") || 
            lower.contains("3 years") || lower.contains("3 year")) {
            if (lower.contains("3-5") || lower.contains("3 to 5")) {
                return "3–5 Years";
            }
            return "1–3 Years";
        }
        if (lower.contains("3-5 year") || lower.contains("3-5 years") || lower.contains("3 to 5 year") || 
            lower.contains("3 to 5 years") || lower.contains("4 years") || lower.contains("4 year") || 
            lower.contains("5 years") || lower.contains("5 year")) {
            if (lower.contains("5+") || lower.contains("5+ years") || lower.contains("5 or more")) {
                return "5+ Years";
            }
            return "3–5 Years";
        }
        if (lower.contains("5+ year") || lower.contains("5+ years") || lower.contains("5 to 10") || 
            lower.contains("6 years") || lower.contains("7 years") || lower.contains("8 years") || 
            lower.contains("10 years") || lower.contains("senior") || lower.contains("lead") || 
            lower.contains("principal")) {
            return "5+ Years";
        }
        return "1–3 Years";
    }

    private String monthsToExperienceLabel(int months) {
        int years = months / 12;
        if (years <= 1) {
            return "Fresher (0–1 Years)";
        } else if (years <= 3) {
            return "1–3 Years";
        } else if (years <= 5) {
            return "3–5 Years";
        } else {
            return "5+ Years";
        }
    }

    private String mapStringToExperience(String exp) {
        String lower = exp.toLowerCase();
        if (lower.contains("0") || lower.contains("fresher") || lower.contains("entry")) {
            return "Fresher (0–1 Years)";
        }
        if (lower.contains("1") || lower.contains("2") || lower.contains("3")) {
            if (lower.contains("3-5") || lower.contains("3 to 5")) {
                return "3–5 Years";
            }
            return "1–3 Years";
        }
        if (lower.contains("3") || lower.contains("4") || lower.contains("5")) {
            if (lower.contains("5+")) return "5+ Years";
            return "3–5 Years";
        }
        if (lower.contains("5") || lower.contains("6") || lower.contains("7") || lower.contains("8") || 
            lower.contains("9") || lower.contains("10")) {
            return "5+ Years";
        }
        return "1–3 Years";
    }

    private String formatSalary(String salary, String currencyCode, String location) {
        if (salary == null || salary.trim().isEmpty() || salary.equalsIgnoreCase("null")) {
            return "Salary Undisclosed";
        }
        if (salary.contains("$") || salary.contains("₹") || salary.contains("€") || salary.contains("£") || salary.contains("Rs")) {
            return salary;
        }

        String symbol = "$";
        if (currencyCode != null && !currencyCode.trim().isEmpty()) {
            String code = currencyCode.trim().toUpperCase();
            if (code.equals("INR")) {
                symbol = "₹";
            } else if (code.equals("USD")) {
                symbol = "$";
            } else if (code.equals("EUR")) {
                symbol = "€";
            } else if (code.equals("GBP")) {
                symbol = "£";
            } else {
                symbol = code + " ";
            }
        } else if (location != null) {
            String locLower = location.toLowerCase();
            if (locLower.contains("india") || locLower.contains("bangalore") || locLower.contains("mumbai") || 
                locLower.contains("delhi") || locLower.contains("chennai") || locLower.contains("hyderabad") || 
                locLower.contains("pune") || locLower.contains("kolkata") || locLower.contains("noida") || locLower.contains("gurgaon")) {
                symbol = "₹";
            }
        }

        if (salary.contains("-")) {
            String[] parts = salary.split("-");
            if (parts.length == 2) {
                String p1 = formatSingleSalary(parts[0].trim(), symbol);
                String p2 = formatSingleSalary(parts[1].trim(), symbol);
                return p1 + " - " + p2;
            }
        }
        return formatSingleSalary(salary.trim(), symbol);
    }

    private String formatSingleSalary(String amount, String symbol) {
        try {
            String digits = amount.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) return amount;
            long val = Long.parseLong(digits);
            java.text.NumberFormat nf;
            if (symbol.equals("₹")) {
                nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("en", "IN"));
                String formatted = nf.format(val);
                formatted = formatted.replaceAll("[^0-9.,]", "").trim();
                if (formatted.endsWith(".00")) {
                    formatted = formatted.substring(0, formatted.length() - 3);
                }
                return symbol + formatted;
            } else {
                nf = java.text.NumberFormat.getNumberInstance(java.util.Locale.US);
                return symbol + nf.format(val);
            }
        } catch (Exception e) {
            return symbol + amount;
        }
    }

    // --- Saved Jobs Methods ---

    @Transactional
    public void saveJob(Integer userId, Long jobId) {
        if (savedJobRepository.existsByUserIdAndJobId(userId, jobId)) {
            return;
        }
        Job job = jobrepository.findById(jobId)
            .orElseThrow(() -> new RuntimeException("Job not found with id: " + jobId));
        SavedJob saved = SavedJob.builder()
            .userId(userId)
            .job(job)
            .build();
        savedJobRepository.save(saved);
    }

    public List<Job> getSavedJobs(Integer userId) {
        return savedJobRepository.findByUserId(userId).stream()
            .map(SavedJob::getJob)
            .collect(Collectors.toList());
    }

    @Transactional
    public void deleteSavedJob(Integer userId, Long jobId) {
        savedJobRepository.deleteByUserIdAndJobId(userId, jobId);
    }

    // --- Dynamic Search & Filter implementation ---

    public List<Job> filterJobs(String role, String location, String experience, String remoteType,
                                String company, String employmentType, String salaryRange,
                                String datePosted, String skills) {
        List<Job> allJobs = jobrepository.findAll();

        return allJobs.stream()
            .filter(job -> Boolean.TRUE.equals(job.isActive()))  // Only active jobs
            .filter(job -> Boolean.TRUE.equals(job.getIsIndiaJob())) // Only India-based jobs
            .filter(job -> matchesRole(job, role))
            .filter(job -> matchesLocation(job, location))
            .filter(job -> matchesExperience(job, experience))
            .filter(job -> matchesRemoteType(job, remoteType))
            .filter(job -> matchesCompany(job, company))
            .filter(job -> matchesEmploymentType(job, employmentType))
            .filter(job -> matchesSalaryRange(job, salaryRange))
            .filter(job -> matchesDatePosted(job, datePosted))
            .filter(job -> matchesSkills(job, skills))
            .collect(Collectors.toList());
    }


    private boolean matchesRole(Job job, String role) {
        if (role == null || role.trim().isEmpty()) return true;
        return job.getRole() != null && job.getRole().toLowerCase().contains(role.trim().toLowerCase());
    }

    private boolean matchesLocation(Job job, String location) {
        if (location == null || location.trim().isEmpty()) return true;
        return job.getLocation() != null && job.getLocation().toLowerCase().contains(location.trim().toLowerCase());
    }

    private boolean matchesExperience(Job job, String experience) {
        if (experience == null || experience.trim().isEmpty() || experience.equalsIgnoreCase("Any")) return true;
        String jobExp = job.getExperience();
        if (jobExp == null || jobExp.trim().isEmpty()) {
            jobExp = extractExperienceFromText(job.getDescription());
        }
        return jobExp != null && jobExp.equalsIgnoreCase(experience.trim());
    }

    private boolean matchesRemoteType(Job job, String remoteType) {
        if (remoteType == null || remoteType.trim().isEmpty() || remoteType.equalsIgnoreCase("Any")) return true;
        String rt = remoteType.trim().toLowerCase();
        String loc = job.getLocation() != null ? job.getLocation().toLowerCase() : "";
        String desc = job.getDescription() != null ? job.getDescription().toLowerCase() : "";
        
        boolean isRemote = loc.contains("remote") || desc.contains("remote");
        boolean isHybrid = loc.contains("hybrid") || desc.contains("hybrid");
        boolean isOnSite = !isRemote && !isHybrid;
        
        if (rt.equals("remote")) return isRemote;
        if (rt.equals("hybrid")) return isHybrid;
        if (rt.equals("on-site") || rt.equals("onsite")) return isOnSite;
        return true;
    }

    private boolean matchesCompany(Job job, String company) {
        if (company == null || company.trim().isEmpty()) return true;
        return job.getCompanyName() != null && job.getCompanyName().toLowerCase().contains(company.trim().toLowerCase());
    }

    private boolean matchesEmploymentType(Job job, String employmentType) {
        if (employmentType == null || employmentType.trim().isEmpty() || employmentType.equalsIgnoreCase("Any")) return true;
        return job.getJobType() != null && job.getJobType().toLowerCase().contains(employmentType.trim().toLowerCase());
    }

    private boolean matchesSalaryRange(Job job, String salaryRange) {
        if (salaryRange == null || salaryRange.trim().isEmpty() || salaryRange.equalsIgnoreCase("Any")) return true;
        
        String sal = job.getSalary();
        if (sal == null || sal.trim().isEmpty() || sal.equalsIgnoreCase("Salary Undisclosed")) {
            return false;
        }
        
        long jobSal = parseNumericSalary(sal);
        if (jobSal == 0) return true;
        
        try {
            if (salaryRange.endsWith("+")) {
                long min = Long.parseLong(salaryRange.replace("+", "").trim());
                return jobSal >= min;
            } else if (salaryRange.contains("-")) {
                String[] parts = salaryRange.split("-");
                if (parts.length == 2) {
                    long min = Long.parseLong(parts[0].trim());
                    long max = Long.parseLong(parts[1].trim());
                    return jobSal >= min && jobSal <= max;
                }
            }
        } catch (Exception e) {
            return true;
        }
        return true;
    }

    private long parseNumericSalary(String salaryStr) {
        if (salaryStr == null) return 0;
        String clean = salaryStr.toLowerCase();
        
        if (clean.contains("-")) {
            String[] parts = clean.split("-");
            if (parts.length > 0) {
                clean = parts[0];
            }
        }
        
        String digits = clean.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return 0;
        try {
            long val = Long.parseLong(digits);
            if (salaryStr.contains("$") && val < 500000) {
                val = val * 83; // Convert to INR
            }
            return val;
        } catch (Exception e) {
            return 0;
        }
    }

    private boolean matchesDatePosted(Job job, String datePosted) {
        if (datePosted == null || datePosted.trim().isEmpty() || datePosted.equalsIgnoreCase("Anytime")) return true;
        if (job.getCreatedAt() == null) return false;
        
        LocalDateTime now = LocalDateTime.now();
        String dp = datePosted.trim().toLowerCase();
        
        if (dp.contains("24 hours") || dp.contains("day")) {
            return job.getCreatedAt().isAfter(now.minusDays(1));
        } else if (dp.contains("week")) {
            return job.getCreatedAt().isAfter(now.minusWeeks(1));
        } else if (dp.contains("month")) {
            return job.getCreatedAt().isAfter(now.minusMonths(1));
        }
        return true;
    }

    private boolean matchesSkills(Job job, String skillsFilter) {
        if (skillsFilter == null || skillsFilter.trim().isEmpty()) return true;
        if (job.getRequiredSkills() == null || job.getRequiredSkills().trim().isEmpty()) return false;
        
        List<String> filterSkills = Arrays.stream(skillsFilter.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());
            
        List<String> jobSkills = Arrays.stream(job.getRequiredSkills().split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());
            
        for (String fs : filterSkills) {
            for (String js : jobSkills) {
                if (SkillNormalizer.areSkillsEquivalent(fs, js)) {
                    return true;
                }
            }
        }
        return false;
    }

}