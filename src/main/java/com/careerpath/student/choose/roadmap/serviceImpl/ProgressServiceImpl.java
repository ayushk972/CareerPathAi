package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.ProgressService;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import com.careerpath.student.choose.profile.Profile;
import com.careerpath.student.choose.profile.ProfileRepository;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressServiceImpl implements ProgressService {

    private final UserTopicProgressRepository topicProgressRepository;
    private final UserRoadmapProgressRepository roadmapProgressRepository;
    private final RoadmapTopicRepository topicRepository;
    private final RoadmapStageRepository stageRepository;
    private final TopicDependencyRepository dependencyRepository;
    private final AssessmentRepository assessmentRepository;
    private final CareerTrackServiceImpl careerTrackService;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserProgressDTO completeTopic(Integer userId, TopicCompleteRequest request) {
        UserTopicProgress utp = topicProgressRepository
            .findByUserIdAndTopicId(userId, request.getTopicId())
            .orElseThrow(() -> new RuntimeException("Topic progress not found. Are you enrolled in this track?"));

        if (utp.getStatus() == TopicStatus.LOCKED) {
            throw new RuntimeException("Topic is locked. Complete prerequisites first.");
        }

        // Dynamic prerequisite check
        for (TopicDependency dep : utp.getTopic().getDependencies()) {
            RoadmapTopic prereq = dep.getPrerequisiteTopic();
            boolean completed = topicProgressRepository.findByUserIdAndTopicId(userId, prereq.getId())
                .map(p -> p.getStatus() == TopicStatus.COMPLETED)
                .orElse(false);
            if (!completed) {
                throw new RuntimeException("Cannot complete topic: Prerequisite '" + prereq.getTopicName() + "' is not completed.");
            }
        }

        Optional<Assessment> assessment = assessmentRepository.findByTopicId(request.getTopicId());
        boolean passedAssessment = true;
        int score = request.getAssessmentScore() != null ? request.getAssessmentScore() : 100;

        if (assessment.isPresent() && !Boolean.TRUE.equals(request.getSkipAssessment())) {
            int passingScore = assessment.get().getPassingScore();
            passedAssessment = score >= passingScore;
            utp.setAssessmentScore(score);
        }

        if (passedAssessment) {
            utp.setStatus(TopicStatus.COMPLETED);
            utp.setAssessmentPassed(true);
            utp.setCompletedAt(LocalDateTime.now());
            topicProgressRepository.save(utp);
            checkAndCompleteUserSkill(userId, utp.getTopic().getStage().getCareerTrack().getId(), utp.getTopic().getTopicName(), utp.getTopic().getStage().getCareerTrack().getName());
            checkAndUnlockTopics(userId, request.getTopicId());
            recalculateProgress(userId, utp.getTopic().getStage().getCareerTrack().getId());
        } else {
            utp.setAssessmentScore(score);
            utp.setStatus(TopicStatus.IN_PROGRESS);
            topicProgressRepository.save(utp);
        }

        return buildUserProgressDTO(userId, utp.getTopic().getStage().getCareerTrack().getId());
    }

    private void checkAndUnlockTopics(Integer userId, Long completedTopicId) {
        List<TopicDependency> dependents = dependencyRepository.findByPrerequisiteTopicId(completedTopicId);
        for (TopicDependency dep : dependents) {
            RoadmapTopic nextTopic = dep.getTopic();
            List<TopicDependency> allPrereqs = dependencyRepository.findByTopicId(nextTopic.getId());
            boolean allCompleted = allPrereqs.stream().allMatch(prereq -> {
                Optional<UserTopicProgress> p = topicProgressRepository
                    .findByUserIdAndTopicId(userId, prereq.getPrerequisiteTopic().getId());
                return p.isPresent() && p.get().getStatus() == TopicStatus.COMPLETED;
            });
            if (allCompleted) {
                Optional<UserTopicProgress> nextUtp = topicProgressRepository
                    .findByUserIdAndTopicId(userId, nextTopic.getId());
                nextUtp.ifPresent(p -> {
                    if (p.getStatus() == TopicStatus.LOCKED) {
                        p.setStatus(TopicStatus.UNLOCKED);
                        topicProgressRepository.save(p);
                    }
                });
            }
        }
    }

    private void recalculateProgress(Integer userId, Long trackId) {
        long total = topicRepository.countByCareerTrackId(trackId);
        long completed = topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId);
        double progress = total > 0 ? (double) completed / total * 100.0 : 0.0;
        final double finalProgress = Math.round(progress * 10.0) / 10.0;

        roadmapProgressRepository.findByUserIdAndCareerTrackId(userId, trackId).ifPresent(urp -> {
            urp.setOverallProgressPercent(finalProgress);
            if (finalProgress >= 100.0) {
                urp.setStatus(RoadmapStatus.COMPLETED);
                urp.setEstimatedCompletionDate(LocalDate.now());
            }
            roadmapProgressRepository.save(urp);
        });
    }

    @Override
    public RoadmapStageDTO getStageProgress(Integer userId, Long stageId) {
        RoadmapStage stage = stageRepository.findById(stageId)
            .orElseThrow(() -> new RuntimeException("Stage not found"));
        return careerTrackService.buildStageDTO(stage, userId);
    }

    @Override
    public Double getOverallProgress(Integer userId, Long trackId) {
        return roadmapProgressRepository.findByUserIdAndCareerTrackId(userId, trackId)
            .map(UserRoadmapProgress::getOverallProgressPercent)
            .orElse(0.0);
    }

    @Override
    public List<RoadmapStageDTO> getAllStagesProgress(Integer userId, Long trackId) {
        return stageRepository.findByCareerTrackIdOrderByStageOrderAsc(trackId).stream()
            .map(stage -> careerTrackService.buildStageDTO(stage, userId))
            .collect(Collectors.toList());
    }

    @Override
    public List<RoadmapTopicDTO> getUnlockedTopics(Integer userId, Long trackId) {
        return topicProgressRepository.findByUserIdAndStatus(userId, TopicStatus.UNLOCKED).stream()
            .filter(utp -> utp.getTopic().getStage().getCareerTrack().getId().equals(trackId))
            .map(utp -> careerTrackService.buildTopicDTO(utp.getTopic(), userId))
            .collect(Collectors.toList());
    }

    private UserProgressDTO buildUserProgressDTO(Integer userId, Long trackId) {
        UserRoadmapProgress urp = roadmapProgressRepository
            .findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("Progress not found"));
        long total = topicRepository.countByCareerTrackId(trackId);
        long completed = topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId);
        CareerTrackDTO trackDTO = careerTrackService.getTrackWithProgress(trackId, userId);
        return UserProgressDTO.builder()
            .progressId(urp.getId())
            .userId(userId)
            .careerTrack(trackDTO)
            .overallProgressPercent(urp.getOverallProgressPercent())
            .startDate(urp.getStartDate())
            .estimatedCompletionDate(urp.getEstimatedCompletionDate())
            .status(urp.getStatus().name())
            .dailyStudyHours(urp.getDailyStudyHours())
            .completedTopics(completed)
            .totalTopics(total)
            .stages(trackDTO.getStages())
            .build();
    }

    private void checkAndCompleteUserSkill(Integer userId, Long trackId, String skillName, String categoryName) {
        // Find all topics in this track that match the skill name (case-insensitive)
        List<RoadmapTopic> matchingTopics = topicRepository.findAllByCareerTrackId(trackId).stream()
            .filter(t -> t.getTopicName().equalsIgnoreCase(skillName))
            .collect(Collectors.toList());

        if (matchingTopics.isEmpty()) {
            return;
        }

        // Check if all of them are completed
        boolean allCompleted = matchingTopics.stream().allMatch(t -> {
            Optional<UserTopicProgress> utpOpt = topicProgressRepository.findByUserIdAndTopicId(userId, t.getId());
            return utpOpt.isPresent() && utpOpt.get().getStatus() == TopicStatus.COMPLETED;
        });

        if (allCompleted) {
            updateUserSkillStatus(userId, skillName, categoryName, "COMPLETED");
            updateProfileSkillsForCompletedTopic(userId, skillName);
        }
    }

    private void updateUserSkillStatus(Integer userId, String topicName, String categoryName, String status) {
        Skill skill = skillRepository.findBySkillNameIgnoreCase(topicName)
            .orElseGet(() -> {
                Skill newSkill = new Skill();
                newSkill.setSkillName(topicName);
                newSkill.setCategory(categoryName);
                return skillRepository.save(newSkill);
            });

        UserSkill userSkill = userSkillRepository.findByUserIdAndSkillId(userId.longValue(), skill.getId())
            .orElseGet(() -> {
                UserSkill newUs = new UserSkill();
                newUs.setUserId(userId.longValue());
                newUs.setSkillId(skill.getId());
                return newUs;
            });

        // Only update if the target status is COMPLETED or if the current status is not COMPLETED
        if ("COMPLETED".equalsIgnoreCase(status) || !"COMPLETED".equalsIgnoreCase(userSkill.getStatus())) {
            userSkill.setStatus(status);
            userSkillRepository.save(userSkill);
        }
    }

    private void updateProfileSkillsForCompletedTopic(Integer userId, String topicName) {
        Optional<Profile> profileOpt = profileRepository.findByUserId(userId);
        if (profileOpt.isPresent()) {
            Profile profile = profileOpt.get();
            String currentSkills = profile.getSkills();
            if (currentSkills == null || currentSkills.trim().isEmpty()) {
                profile.setSkills(topicName);
            } else {
                java.util.List<String> skillList = new java.util.ArrayList<>(
                    java.util.Arrays.stream(currentSkills.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toList())
                );
                
                boolean exists = skillList.stream()
                    .anyMatch(s -> s.equalsIgnoreCase(topicName));
                
                if (!exists) {
                    skillList.add(topicName);
                    profile.setSkills(String.join(", ", skillList));
                }
            }
            profileRepository.save(profile);
        } else {
            userRepository.findById(userId).ifPresent(user -> {
                Profile profile = new Profile();
                profile.setUser(user);
                profile.setCollege(user.getCollege());
                profile.setBranch(user.getBranch());
                profile.setYearOfStudy(user.getYearOfStudy());
                profile.setCareerGoal(user.getCareerGoal());
                profile.setSkills(topicName);
                profile.setProfileCompletion(30);
                profileRepository.save(profile);
            });
        }
    }

    @Override
    @Transactional
    public UserProgressDTO startTopic(Integer userId, Long topicId) {
        UserTopicProgress utp = topicProgressRepository
            .findByUserIdAndTopicId(userId, topicId)
            .orElseThrow(() -> new RuntimeException("Topic progress not found. Are you enrolled in this track?"));

        if (utp.getStatus() == TopicStatus.LOCKED) {
            throw new RuntimeException("Topic is locked. Complete prerequisites first.");
        }

        if (utp.getStatus() != TopicStatus.COMPLETED) {
            utp.setStatus(TopicStatus.IN_PROGRESS);
            topicProgressRepository.save(utp);

            // Sync with UserSkill status to IN_PROGRESS
            updateUserSkillStatus(userId, utp.getTopic().getTopicName(), 
                                  utp.getTopic().getStage().getCareerTrack().getName(), "IN_PROGRESS");
        }

        return buildUserProgressDTO(userId, utp.getTopic().getStage().getCareerTrack().getId());
    }

    @Override
    public CurrentPositionDTO getCurrentPosition(Integer userId, Long trackId) {
        UserRoadmapProgress urp = roadmapProgressRepository
            .findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("Progress not found. Are you enrolled in this track?"));

        if (urp.getLastVisitedTopic() == null) {
            return CurrentPositionDTO.builder()
                .userId(userId)
                .careerTrackId(trackId)
                .build();
        }

        RoadmapTopic topic = urp.getLastVisitedTopic();
        return CurrentPositionDTO.builder()
            .userId(userId)
            .careerTrackId(trackId)
            .stageId(topic.getStage().getId())
            .topicId(topic.getId())
            .currentStage(topic.getStage().getStageName())
            .currentTopic(topic.getTopicName())
            .build();
    }

    @Override
    @Transactional
    public void updateCurrentPosition(Integer userId, Long trackId, Long topicId) {
        UserRoadmapProgress urp = roadmapProgressRepository
            .findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("Progress not found. Are you enrolled in this track?"));

        RoadmapTopic topic = topicRepository.findById(topicId)
            .orElseThrow(() -> new RuntimeException("Topic not found"));

        if (!topic.getStage().getCareerTrack().getId().equals(trackId)) {
            throw new RuntimeException("Topic does not belong to the requested career track");
        }

        urp.setLastVisitedTopic(topic);
        roadmapProgressRepository.save(urp);
    }
}

