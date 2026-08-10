package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.job.entity.Job;
import com.careerpath.student.choose.job.repository.JobRepository;
import com.careerpath.student.choose.roadmap.dto.JobMatchDTO;
import com.careerpath.student.choose.roadmap.dto.JobMatchRequest;
import com.careerpath.student.choose.roadmap.entity.RoadmapTopic;
import com.careerpath.student.choose.roadmap.entity.TopicStatus;
import com.careerpath.student.choose.roadmap.entity.UserRoadmapProgress;
import com.careerpath.student.choose.roadmap.repo.RoadmapTopicRepository;
import com.careerpath.student.choose.roadmap.repo.UserRoadmapProgressRepository;
import com.careerpath.student.choose.roadmap.repo.UserTopicProgressRepository;
import com.careerpath.student.choose.roadmap.service.JobMatchService;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;
import com.careerpath.student.choose.job.util.SkillNormalizer;

@Service
@RequiredArgsConstructor
public class JobMatchServiceImpl implements JobMatchService {

    private final UserSkillRepository userSkillRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final UserRoadmapProgressRepository roadmapProgressRepository;
    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final RoadmapTopicRepository topicRepository;

    @Override
    public JobMatchDTO matchJob(Integer userId, JobMatchRequest request) {
        List<String> requiredSkills = new ArrayList<>();
        String jobTitle = request.getJobTitle();
        String companyName = request.getCompanyName();
        Long jobId = request.getJobId();

        if (jobId != null) {
            Job job = jobRepository.findById(jobId).orElse(null);
            if (job != null) {
                jobTitle = job.getRole();
                companyName = job.getCompanyName();
                if (job.getRequiredSkills() != null && !job.getRequiredSkills().trim().isEmpty()) {
                    requiredSkills = Arrays.stream(job.getRequiredSkills().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList());
                }
            }
        }

        if (requiredSkills.isEmpty() && request.getJobRequiredSkills() != null) {
            requiredSkills = request.getJobRequiredSkills().stream()
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        }

        Set<String> userSkillNames = getUserSkillNames(userId);

        List<String> matched = requiredSkills.stream()
            .filter(req -> userSkillNames.stream()
                .anyMatch(us -> SkillNormalizer.areSkillsEquivalent(us, req)))
            .collect(Collectors.toList());

        List<String> missingSkills = requiredSkills.stream()
            .filter(req -> matched.stream().noneMatch(m -> SkillNormalizer.areSkillsEquivalent(m, req)))
            .collect(Collectors.toList());

        double matchPct = requiredSkills.isEmpty() ? 100.0 :
            Math.round((double) matched.size() / requiredSkills.size() * 1000.0) / 10.0;

        String level;
        if (matchPct >= 85) level = "EXCELLENT";
        else if (matchPct >= 65) level = "GOOD";
        else if (matchPct >= 40) level = "FAIR";
        else level = "POOR";

        // Generate recommendations for missing skills
        List<UserRoadmapProgress> activeRoadmaps = roadmapProgressRepository.findByUserId(userId);
        List<Long> activeTrackIds = activeRoadmaps.stream()
            .map(urp -> urp.getCareerTrack().getId())
            .collect(Collectors.toList());

        List<String> recommendedTopics = new ArrayList<>();
        for (String missing : missingSkills) {
            List<RoadmapTopic> matchingTopics = new ArrayList<>();
            for (Long trackId : activeTrackIds) {
                List<RoadmapTopic> trackTopics = topicRepository.findAllByCareerTrackId(trackId);
                for (RoadmapTopic t : trackTopics) {
                    if (t.getTopicName() != null && t.getTopicName().equalsIgnoreCase(missing)) {
                        matchingTopics.add(t);
                    }
                }
            }
            if (matchingTopics.isEmpty()) {
                // Check in other tracks
                matchingTopics = topicRepository.findAll().stream()
                    .filter(t -> t.getTopicName() != null && t.getTopicName().equalsIgnoreCase(missing))
                    .collect(Collectors.toList());
            }

            for (RoadmapTopic t : matchingTopics) {
                String rec = t.getTopicName() + " (" + t.getStage().getCareerTrack().getName() + " -> " + t.getStage().getStageName() + ")";
                if (!recommendedTopics.contains(rec)) {
                    recommendedTopics.add(rec);
                }
            }
        }

        return JobMatchDTO.builder()
            .jobTitle(jobTitle)
            .companyName(companyName)
            .jobId(jobId)
            .matchPercentage(matchPct)
            .matchedSkills(matched)
            .missingSkills(missingSkills)
            .recommendedTopics(recommendedTopics)
            .matchLevel(level)
            .build();
    }

    @Override
    public List<JobMatchDTO> matchAllJobs(Integer userId) {
        List<Job> allJobs = jobRepository.findAll().stream()
            .filter(job -> Boolean.TRUE.equals(job.isActive()))
            .filter(job -> Boolean.TRUE.equals(job.getIsIndiaJob()))
            .collect(Collectors.toList());
        List<JobMatchDTO> results = new ArrayList<>();
        for (Job job : allJobs) {
            List<String> requiredSkills = new ArrayList<>();
            if (job.getRequiredSkills() != null && !job.getRequiredSkills().trim().isEmpty()) {
                requiredSkills = Arrays.stream(job.getRequiredSkills().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            }

            JobMatchRequest req = JobMatchRequest.builder()
                .userId(userId)
                .jobId(job.getId())
                .jobTitle(job.getRole())
                .companyName(job.getCompanyName())
                .jobRequiredSkills(requiredSkills)
                .build();
            results.add(matchJob(userId, req));
        }
        // Sort by match percentage descending
        results.sort((a, b) -> Double.compare(b.getMatchPercentage(), a.getMatchPercentage()));
        return results;
    }


    private Set<String> getUserSkillNames(Integer userId) {
        Set<String> skills = new HashSet<>();
        
        // 1. From UserSkill (completed or learned)
        Map<Long, String> skillIdToNameMap = skillRepository.findAll().stream()
            .filter(s -> s.getSkillName() != null)
            .collect(Collectors.toMap(Skill::getId, Skill::getSkillName, (a, b) -> a));

        userSkillRepository.findByUserId(userId.longValue()).stream()
            .filter(us -> "COMPLETED".equalsIgnoreCase(us.getStatus()) || "Learned".equalsIgnoreCase(us.getStatus()))
            .map(us -> skillIdToNameMap.get(us.getSkillId()))
            .filter(Objects::nonNull)
            .forEach(skills::add);

        // 2. From completed topic progress
        topicProgressRepository.findByUserIdAndStatus(userId, TopicStatus.COMPLETED).stream()
            .map(utp -> utp.getTopic().getTopicName())
            .filter(Objects::nonNull)
            .forEach(skills::add);

        return skills;
    }
}
