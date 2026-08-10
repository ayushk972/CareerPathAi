package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.*;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRoadmapProgressRepository roadmapProgressRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final RoadmapTopicRepository topicRepository;
    private final RoadmapProjectRepository projectRepository;
    private final DsaProgressRepository dsaProgressRepository;
    private final CareerReadinessService careerReadinessService;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;

    @Override
    public DashboardDTO getDashboard(Integer userId) {
        Optional<UserRoadmapProgress> activeOpt = roadmapProgressRepository.findByUserId(userId)
            .stream().filter(r -> r.getStatus() == RoadmapStatus.ACTIVE).findFirst();

        String trackName = null;
        Long trackId = null;
        Double progressPercent = 0.0;
        Long topicsCompleted = 0L;
        Long totalTopics = 0L;
        Long projectsCompleted = 0L;
        Long totalProjects = 0L;
        String nextTopic = null;

        if (activeOpt.isPresent()) {
            UserRoadmapProgress urp = activeOpt.get();
            trackId = urp.getCareerTrack().getId();
            trackName = urp.getCareerTrack().getName();
            progressPercent = urp.getOverallProgressPercent();

            // Get skills for the track
            List<Skill> trackSkills = skillRepository.findAllByCareerTrackId(trackId);
            Set<Long> trackSkillIds = trackSkills.stream().map(Skill::getId).collect(Collectors.toSet());

            // Get user skills that are completed/learned
            List<UserSkill> userSkills = userSkillRepository.findByUserId(userId.longValue());
            topicsCompleted = userSkills.stream()
                .filter(us -> trackSkillIds.contains(us.getSkillId()) &&
                    ("COMPLETED".equalsIgnoreCase(us.getStatus()) || "Learned".equalsIgnoreCase(us.getStatus())))
                .count();

            totalTopics = topicRepository.countByCareerTrackId(trackId);
            totalProjects = projectRepository.countByCareerTrackId(trackId);

            final Long currentTrackId = trackId;
            // Next unlocked topic
            List<UserTopicProgress> unlocked = topicProgressRepository
                .findByUserIdAndStatus(userId, TopicStatus.UNLOCKED).stream()
                .filter(utp -> utp.getTopic().getStage().getCareerTrack().getId().equals(currentTrackId))
                .collect(Collectors.toList());
            if (!unlocked.isEmpty()) {
                nextTopic = unlocked.get(0).getTopic().getTopicName();
            }

            // Projects completed = projects where all required topics are done
            List<RoadmapProject> projects = projectRepository.findByCareerTrackId(trackId);
            for (RoadmapProject proj : projects) {
                boolean allDone = proj.getRequiredTopics().stream().allMatch(rt ->
                    topicProgressRepository.findByUserIdAndTopicId(userId, rt.getId())
                        .map(utp -> utp.getStatus() == TopicStatus.COMPLETED).orElse(false));
                if (allDone) projectsCompleted++;
            }


        }

        // DSA Progress
        Optional<DsaProgress> dsaOpt = dsaProgressRepository.findByUserId(userId.longValue());
        Integer easy = 0, medium = 0, hard = 0, streak = 0;
        if (dsaOpt.isPresent()) {
            DsaProgress dsa = dsaOpt.get();
            easy = dsa.getEasyCount();
            medium = dsa.getMediumCount();
            hard = dsa.getHardCount();
            streak = dsa.getStreak();
        }
        int dsaTotal = (easy != null ? easy : 0) + (medium != null ? medium : 0) + (hard != null ? hard : 0);

        // Career Readiness
        CareerReadinessDTO readiness;
        try { readiness = careerReadinessService.getScore(userId); }
        catch (Exception e) { readiness = CareerReadinessDTO.builder().totalScore(0.0).readinessLevel("STARTER").improvementSuggestions(List.of()).build(); }

        return DashboardDTO.builder()
            .currentCareerTrack(trackName)
            .careerTrackId(trackId)
            .progressPercent(progressPercent)
            .topicsCompleted(topicsCompleted)
            .totalTopics(totalTopics)
            .projectsCompleted(projectsCompleted)
            .totalProjects(totalProjects)
            .careerReadinessScore(readiness.getTotalScore())
            .readinessLevel(readiness.getReadinessLevel())
            .dsaEasyCount(easy)
            .dsaMediumCount(medium)
            .dsaHardCount(hard)
            .dsaStreak(streak)
            .dsaTotal(dsaTotal)
            .recommendedNextTopic(nextTopic)
            .improvementSuggestions(readiness.getImprovementSuggestions())
            .build();


    }
}
