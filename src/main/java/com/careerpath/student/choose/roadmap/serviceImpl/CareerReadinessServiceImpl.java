package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.CareerReadinessDTO;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.CareerReadinessService;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import com.careerpath.student.choose.resume.entity.Resume;
import com.careerpath.student.choose.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CareerReadinessServiceImpl implements CareerReadinessService {

    private final CareerReadinessScoreRepository scoreRepository;
    private final UserSkillRepository userSkillRepository;
    private final DsaProgressRepository dsaProgressRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final UserRoadmapProgressRepository roadmapProgressRepository;
    private final RoadmapProjectRepository projectRepository;
    private final ResumeRepository resumeRepository;
    private final RoadmapTopicRepository topicRepository;
    private final SkillRepository skillRepository;

    @Override
    public CareerReadinessDTO calculateScore(Integer userId) {
        List<UserRoadmapProgress> activeRoadmaps = roadmapProgressRepository.findByUserId(userId);

        // 1. Skill Score (30%) - based on user skills in UserSkill matching required topics in active tracks
        double skillRaw = 0.0;
        if (!activeRoadmaps.isEmpty()) {
            List<String> requiredSkillNames = new ArrayList<>();
            for (UserRoadmapProgress urp : activeRoadmaps) {
                List<RoadmapTopic> topics = topicRepository.findAllByCareerTrackId(urp.getCareerTrack().getId());
                for (RoadmapTopic t : topics) {
                    if (t.getTopicName() != null && !requiredSkillNames.contains(t.getTopicName())) {
                        requiredSkillNames.add(t.getTopicName());
                    }
                }
            }
            if (!requiredSkillNames.isEmpty()) {
                Map<Long, String> skillIdToNameMap = skillRepository.findAll().stream()
                    .filter(s -> s.getSkillName() != null)
                    .collect(Collectors.toMap(Skill::getId, Skill::getSkillName, (a, b) -> a));

                List<UserSkill> userSkills = userSkillRepository.findByUserId(userId.longValue());
                long completedRequired = 0;
                for (String reqSkill : requiredSkillNames) {
                    boolean isDone = userSkills.stream().anyMatch(us -> {
                        String name = skillIdToNameMap.get(us.getSkillId());
                        return reqSkill.equalsIgnoreCase(name) && 
                            ("COMPLETED".equalsIgnoreCase(us.getStatus()) || "Learned".equalsIgnoreCase(us.getStatus()));
                    });
                    if (isDone) {
                        completedRequired++;
                    }
                }
                skillRaw = (double) completedRequired / requiredSkillNames.size() * 100.0;
            }
        } else {
            // Fallback if no active roadmaps are present
            List<UserSkill> userSkills = userSkillRepository.findByUserId(userId.longValue());
            long learnedSkills = userSkills.stream()
                .filter(s -> "Learned".equalsIgnoreCase(s.getStatus()) || "COMPLETED".equalsIgnoreCase(s.getStatus()))
                .count();
            skillRaw = userSkills.isEmpty() ? 0.0 : (double) learnedSkills / userSkills.size() * 100.0;
        }

        // 2. Project Score (25%) - calculated from the new project module project requirements completion %
        double projectRaw = 0.0;
        if (!activeRoadmaps.isEmpty()) {
            List<RoadmapProject> allProjects = new ArrayList<>();
            for (UserRoadmapProgress urp : activeRoadmaps) {
                allProjects.addAll(projectRepository.findByCareerTrackId(urp.getCareerTrack().getId()));
            }
            if (!allProjects.isEmpty()) {
                double totalProjPct = 0.0;
                for (RoadmapProject project : allProjects) {
                    List<RoadmapTopic> requiredTopics = project.getRequiredTopics();
                    if (requiredTopics.isEmpty()) {
                        totalProjPct += 100.0;
                    } else {
                        long completedRequired = 0;
                        for (RoadmapTopic topic : requiredTopics) {
                            boolean isCompleted = topicProgressRepository
                                .findByUserIdAndTopicId(userId, topic.getId())
                                .map(utp -> utp.getStatus() == TopicStatus.COMPLETED)
                                .orElse(false);
                            if (isCompleted) {
                                completedRequired++;
                            }
                        }
                        totalProjPct += (double) completedRequired / requiredTopics.size() * 100.0;
                    }
                }
                projectRaw = totalProjPct / allProjects.size();
            }
        }

        // 3. DSA Score (20%) - easy=1pt, medium=2pt, hard=3pt, normalized to 100
        Optional<DsaProgress> dsaOpt = dsaProgressRepository.findByUserId(userId.longValue());
        double dsaRaw = 0.0;
        if (dsaOpt.isPresent()) {
            DsaProgress dsa = dsaOpt.get();
            int total = (dsa.getEasyCount() != null ? dsa.getEasyCount() : 0)
                + (dsa.getMediumCount() != null ? dsa.getMediumCount() * 2 : 0)
                + (dsa.getHardCount() != null ? dsa.getHardCount() * 3 : 0);
            dsaRaw = Math.min(total / 3.0, 100.0);
        }

        // 4. Resume Score (15%) - fetched from Resume module
        Optional<Resume> resumeOpt = Optional.ofNullable(resumeRepository.findTopByUserIdOrderByUploadedAtDesc(userId.longValue()));
        double resumeRaw = 0.0;
        if (resumeOpt.isPresent()) {
            Resume r = resumeOpt.get();
            resumeRaw = r.getAtsScore() != null ? r.getAtsScore().doubleValue() : 0.0;
        }

        // 5. Mock Interview Score (10%) - stubbed at 0.0 (Mock Interview module does not exist yet)
        double mockRaw = 0.0;

        double totalScore = (skillRaw * 0.30) + (projectRaw * 0.25)
            + (dsaRaw * 0.20) + (resumeRaw * 0.15) + (mockRaw * 0.10);
        totalScore = Math.round(totalScore * 10.0) / 10.0;

        CareerReadinessScore score = scoreRepository.findByUserId(userId)
            .orElse(CareerReadinessScore.builder().userId(userId).build());
        score.setSkillScore(Math.round(skillRaw * 10.0) / 10.0);
        score.setProjectScore(Math.round(projectRaw * 10.0) / 10.0);
        score.setDsaScore(Math.round(dsaRaw * 10.0) / 10.0);
        score.setResumeScore(Math.round(resumeRaw * 10.0) / 10.0);
        score.setMockInterviewScore(Math.round(mockRaw * 10.0) / 10.0);
        score.setTotalScore(totalScore);
        score.setCalculatedAt(LocalDateTime.now());
        scoreRepository.save(score);

        return buildDTO(score);
    }

    @Override
    public CareerReadinessDTO getScore(Integer userId) {
        return scoreRepository.findByUserId(userId)
            .map(this::buildDTO)
            .orElseGet(() -> calculateScore(userId));
    }

    private CareerReadinessDTO buildDTO(CareerReadinessScore score) {
        List<String> suggestions = new ArrayList<>();
        if (score.getSkillScore() < 60) suggestions.add("Complete more skills in your roadmap (target: 60%+)");
        if (score.getProjectScore() < 50) suggestions.add("Build more projects from your career track");
        if (score.getDsaScore() < 40) suggestions.add("Practice DSA: target 50+ easy, 30+ medium problems");
        if (score.getResumeScore() < 60) suggestions.add("Upload and improve your resume (target ATS score: 70+)");
        
        // Flag Mock Interviews as a stub
        suggestions.add("Mock Interviews: [STUB] Mock Interview module does not exist yet. Using a default score of 0%.");

        if (suggestions.size() == 1) suggestions.add("You are job ready! Keep building and polishing your portfolio.");

        String level;
        double total = score.getTotalScore();
        if (total >= 80) level = "EXCEPTIONAL";
        else if (total >= 60) level = "READY";
        else if (total >= 40) level = "DEVELOPING";
        else level = "STARTER";

        return CareerReadinessDTO.builder()
            .totalScore(score.getTotalScore())
            .skillScore(score.getSkillScore())
            .projectScore(score.getProjectScore())
            .dsaScore(score.getDsaScore())
            .resumeScore(score.getResumeScore())
            .mockInterviewScore(score.getMockInterviewScore())
            .readinessLevel(level)
            .improvementSuggestions(suggestions)
            .calculatedAt(score.getCalculatedAt())
            .build();
    }
}
