package com.careerpath.student.choose.job.service;

import com.careerpath.student.choose.job.entity.Job;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
@Slf4j
public class JobExtractionService {

    // Regex pattern for Experience Extraction
    private static final Pattern PATTERN_7_PLUS = Pattern.compile("\\b7\\+\\s*years?\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_5_PLUS = Pattern.compile("\\b(5\\+\\s*years?|5\\s*or\\s*more\\s*years?)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_3_5 = Pattern.compile("\\b(3\\s*-\\s*5\\s*years?|3\\s*to\\s*5\\s*years?)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_2_PLUS = Pattern.compile("\\b(2\\+\\s*years?|at\\s*least\\s*2\\s*years?|minimum\\s*2\\s*years?)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_1_3 = Pattern.compile("\\b(1\\s*-\\s*3\\s*years?|1\\s*to\\s*3\\s*years?|minimum\\s*1\\s*year)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_FRESHER = Pattern.compile("\\b(fresher|freshers|0\\s*-\\s*1\\s*years?|0\\s*years?)\\b", Pattern.CASE_INSENSITIVE);

    // Map of normalized technologies to their detection patterns
    private static final Map<String, Pattern> TECH_PATTERNS = new LinkedHashMap<>();

    static {
        TECH_PATTERNS.put("Java", Pattern.compile("\\b(core\\s+)?java(\\s+(8|11|17|21))?\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Spring Boot", Pattern.compile("\\bspring(\\s+(boot|mvc|framework))?\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("SQL", Pattern.compile("\\bsql\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("MySQL", Pattern.compile("\\bmysql\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("PostgreSQL", Pattern.compile("\\b(postgresql|postgres)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Oracle", Pattern.compile("\\boracle\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("MongoDB", Pattern.compile("\\bmongodb\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("React", Pattern.compile("\\b(react|reactjs|react\\.js)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Angular", Pattern.compile("\\b(angular|angularjs|angular\\.js)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Vue", Pattern.compile("\\b(vue|vuejs|vue\\.js)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("HTML", Pattern.compile("\\bhtml(5)?\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("CSS", Pattern.compile("\\bcss(3)?\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("JavaScript", Pattern.compile("\\b(javascript|js)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("TypeScript", Pattern.compile("\\b(typescript|ts)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("REST API", Pattern.compile("\\brest\\s+(api|apis|ful)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Microservices", Pattern.compile("\\bmicroservices?\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Hibernate", Pattern.compile("\\bhibernate\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("JPA", Pattern.compile("\\bjpa\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("AWS", Pattern.compile("\\b(aws|amazon\\s+web\\s+services)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Azure", Pattern.compile("\\b(microsoft\\s+)?azure\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("GCP", Pattern.compile("\\b(gcp|google\\s+cloud(\\s+platform)?)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Docker", Pattern.compile("\\bdocker\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Kubernetes", Pattern.compile("\\b(kubernetes|k8s)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Jenkins", Pattern.compile("\\bjenkins\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("CI/CD", Pattern.compile("\\b(ci\\s*\\/\\s*cd|ci\\s*-\\s*cd|continuous\\s+integration)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Git", Pattern.compile("\\b(git|github|gitlab)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Python", Pattern.compile("\\bpython\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Django", Pattern.compile("\\bdjango\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("Flask", Pattern.compile("\\bflask\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("FastAPI", Pattern.compile("\\bfastapi\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("C++", Pattern.compile("\\b(c\\+\\+|cpp)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("C", Pattern.compile("\\b(c\\s+programming|c\\s+language|embedded\\s+c)\\b", Pattern.CASE_INSENSITIVE));
        TECH_PATTERNS.put("C (language)", Pattern.compile("\\bC\\b")); // Case-sensitive boundary for "C" language
    }

    /**
     * Executes description cleaning, experience normalization, and tech extraction.
     */
    public void extractAndClean(Job job) {
        if (job == null) return;

        // 1. Clean description
        String rawDesc = job.getDescription();
        String cleanedDesc = cleanDescription(rawDesc);
        job.setDescriptionClean(cleanedDesc);

        if (cleanedDesc != null) {
            String preview = cleanedDesc.length() <= 300 ? cleanedDesc : cleanedDesc.substring(0, 300);
            job.setDescriptionPreview(preview);
        }

        // 2. Extract experience
        String searchStr = (job.getRole() + " " + (rawDesc != null ? rawDesc : "")).toLowerCase();
        String experience = extractExperience(searchStr);
        job.setExperience(experience);
        job.setExperienceRequired(experience);

        // 3. Extract technologies
        String technologies = extractTechnologies(rawDesc);
        job.setRequiredTechnologies(technologies);

        // 4. Normalize location details
        extractAndNormalizeLocation(job);
    }

    /**
     * Cleans HTML tags, collapses whitespace, and removes duplicate adjacent sentences.
     */
    public String cleanDescription(String description) {
        if (description == null) return null;

        // Strip HTML
        String noHtml = description.replaceAll("<[^>]*>", " ");
        
        // Replace excessive whitespace and line breaks
        String normalizedSpaces = noHtml.replaceAll("\\s+", " ").trim();

        // Split into sentences and deduplicate repeated sentences (boilerplate)
        String[] sentences = normalizedSpaces.split("(?<=[.!?])\\s+");
        Set<String> uniqueSentences = new LinkedHashSet<>();
        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (!trimmed.isEmpty()) {
                uniqueSentences.add(trimmed);
            }
        }

        return String.join(" ", uniqueSentences);
    }

    /**
     * Evaluates text using regex patterns to find standard experience tier.
     */
    private String extractExperience(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        if (PATTERN_7_PLUS.matcher(text).find()) return "7+ Years";
        if (PATTERN_5_PLUS.matcher(text).find()) return "5+ Years";
        if (PATTERN_3_5.matcher(text).find()) return "3-5 Years";
        if (PATTERN_2_PLUS.matcher(text).find()) return "2+ Years";
        if (PATTERN_1_3.matcher(text).find()) return "1-3 Years";
        if (PATTERN_FRESHER.matcher(text).find()) return "Fresher";

        return null;
    }

    /**
     * Evaluates text to identify matching normalized technology tags.
     */
    private String extractTechnologies(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        Set<String> detectedTechs = new LinkedHashSet<>();
        for (Map.Entry<String, Pattern> entry : TECH_PATTERNS.entrySet()) {
            if (entry.getValue().matcher(text).find()) {
                if ("C (language)".equals(entry.getKey())) {
                    detectedTechs.add("C");
                } else {
                    detectedTechs.add(entry.getKey());
                }
            }
        }

        // Return sorted alphabetically
        List<String> sortedTechs = new ArrayList<>(detectedTechs);
        Collections.sort(sortedTechs);

        return String.join(", ", sortedTechs);
    }

    // Configurable list of Indian Cities
    public static final List<String> INDIAN_CITIES = Arrays.asList(
        "bengaluru", "bangalore", "hyderabad", "pune", "chennai", "mumbai", "delhi", "noida", 
        "gurugram", "gurgaon", "kolkata", "ahmedabad", "jaipur", "kochi", "bhubaneswar", "indore", 
        "chandigarh", "lucknow", "coimbatore", "nagpur", "mysore", "visakhapatnam", "thiruvananthapuram"
    );

    // Level 3 Job Description patterns indicating India-based
    private static final List<Pattern> INDIA_DESC_PATTERNS = Arrays.asList(
        Pattern.compile("\\bbased\\s+in\\s+india\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bcandidates\\s+from\\s+india\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bremote\\s+india\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bwork\\s+from\\s+india\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\bpan\\s+india\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\banywhere\\s+in\\s+india\\b", Pattern.CASE_INSENSITIVE),
        Pattern.compile("\\b(bengaluru|bangalore|hyderabad|pune)\\s+office\\b", Pattern.CASE_INSENSITIVE)
    );

    // Remote Accept/Reject patterns
    private static final Pattern PATTERN_REMOTE_INDIA = Pattern.compile("\\b(remote\\s*-\\s*india|india\\s+remote|work\\s+from\\s+home\\s*\\(\\s*india\\s*\\)|anywhere\\s+in\\s+india)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PATTERN_REMOTE_REJECT = Pattern.compile("\\b(worldwide|us\\s+only|europe\\s+only|uk\\s+only|apac)\\b", Pattern.CASE_INSENSITIVE);

    // Foreign locations to reject outright (Level 2)
    private static final List<String> FOREIGN_LOCATIONS = Arrays.asList(
        "united states", "usa", "us", "united kingdom", "uk", "london", "singapore", "germany", "berlin", 
        "canada", "toronto", "australia", "sydney", "europe", "france", "paris", "japan", "tokyo"
    );

    private static class LocationInfo {
        String country;
        String state;
        String city;
        boolean isIndiaJob;
        String confidence; // HIGH, MEDIUM, LOW

        LocationInfo(String country, String state, String city, boolean isIndiaJob, String confidence) {
            this.country = country;
            this.state = state;
            this.city = city;
            this.isIndiaJob = isIndiaJob;
            this.confidence = confidence;
        }
    }

    public void extractAndNormalizeLocation(Job job) {
        if (job == null) return;

        String originalLoc = job.getLocation();
        job.setOriginalLocation(originalLoc);

        String title = job.getRole();
        String desc = job.getDescription();
        String salary = job.getSalary();
        String apiSource = job.getSourceApi();

        // 1. Remote Type Detection
        String remoteType = detectRemoteType(originalLoc, desc);
        job.setRemoteType(remoteType);

        // Run multi-level detection logic
        LocationInfo info = detectIndiaLocation(job, originalLoc, title, desc, salary, apiSource);

        job.setCountry(info.country);
        job.setState(info.state);
        job.setCity(info.city);
        job.setIsIndiaJob(info.isIndiaJob);
        job.setLocationConfidence(info.confidence);
    }

    private String detectRemoteType(String location, String desc) {
        String search = "";
        if (location != null) search += location.toLowerCase() + " ";
        if (desc != null) search += desc.toLowerCase();

        if (search.contains("remote") || search.contains("work from home") || search.contains("wfh") || search.contains("telecommute")) {
            return "REMOTE";
        }
        if (search.contains("hybrid")) {
            return "HYBRID";
        }
        return "ONSITE";
    }

    private LocationInfo detectIndiaLocation(Job job, String location, String title, String desc, String salary, String apiSource) {
        // --- Level 1: Country Field ---
        String initialCountry = job.getCountry();
        if (initialCountry != null && !initialCountry.trim().isEmpty()) {
            String countryClean = initialCountry.trim().toLowerCase();
            if (countryClean.equals("in") || countryClean.equals("india") || countryClean.equals("ind")) {
                return new LocationInfo("India", job.getState(), job.getCity(), true, "HIGH");
            } else {
                return new LocationInfo(initialCountry, job.getState(), job.getCity(), false, "HIGH");
            }
        }

        // --- Level 2: Location field city / country match ---
        if (location != null && !location.trim().isEmpty()) {
            String locLower = location.toLowerCase().trim();

            if (locLower.contains("india") || locLower.endsWith(", in") || locLower.contains("pan india") || locLower.contains("remote in")) {
                String detectedCity = findMatchedCity(locLower);
                return new LocationInfo("India", job.getState(), detectedCity, true, "HIGH");
            }

            String matchedCity = findMatchedCity(locLower);
            if (matchedCity != null) {
                return new LocationInfo("India", job.getState(), matchedCity, true, "HIGH");
            }

            for (String foreign : FOREIGN_LOCATIONS) {
                if (locLower.contains(foreign)) {
                    return new LocationInfo(foreign.substring(0, 1).toUpperCase() + foreign.substring(1), job.getState(), job.getCity(), false, "HIGH");
                }
            }
        }

        // --- Level 4: Remote Jobs analysis ---
        if ("REMOTE".equals(job.getRemoteType())) {
            String searchStr = (location != null ? location : "") + " " + (desc != null ? desc : "");
            if (PATTERN_REMOTE_INDIA.matcher(searchStr).find()) {
                return new LocationInfo("India", job.getState(), job.getCity(), true, "HIGH");
            }

            if (PATTERN_REMOTE_REJECT.matcher(searchStr).find()) {
                return new LocationInfo(null, job.getState(), job.getCity(), false, "HIGH");
            }
        }

        // --- Level 3: Job Description keywords match ---
        if (desc != null && !desc.trim().isEmpty()) {
            for (Pattern p : INDIA_DESC_PATTERNS) {
                if (p.matcher(desc).find()) {
                    return new LocationInfo("India", job.getState(), job.getCity(), true, "MEDIUM");
                }
            }
        }

        // --- Level 5: Salary Currency ---
        if (salary != null && !salary.trim().isEmpty()) {
            String salLower = salary.toLowerCase();
            if (salLower.contains("inr") || salLower.contains("₹") || salLower.contains("rs") || salLower.contains("rs.")) {
                return new LocationInfo("India", job.getState(), job.getCity(), true, "HIGH");
            }
        }

        // Fallback: If ADZUNA source, it's implicitly India-based because Adzuna query URL is targeted to IN.
        if ("ADZUNA".equalsIgnoreCase(apiSource)) {
            return new LocationInfo("India", job.getState(), job.getCity(), true, "HIGH");
        }

        // Default: Unknown location
        log.warn("Job location could not be determined for: {} by {}, Location: {}", title, job.getCompanyName(), location);
        return new LocationInfo(null, job.getState(), job.getCity(), false, "LOW");
    }

    private String findMatchedCity(String locLower) {
        for (String city : INDIAN_CITIES) {
            if (locLower.contains(city)) {
                return city.substring(0, 1).toUpperCase() + city.substring(1);
            }
        }
        return null;
    }
}
