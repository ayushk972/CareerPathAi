package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.RoadmapEnrollmentService;
import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoadmapEnrollmentServiceImpl implements RoadmapEnrollmentService {

    private final UserRoadmapProgressRepository progressRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final CareerTrackRepository trackRepository;
    private final RoadmapTopicRepository topicRepository;
    private final TopicDependencyRepository dependencyRepository;
    private final CareerTrackServiceImpl careerTrackService;
    private final UserSkillRepository userSkillRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserProgressDTO enrollUser(Integer userId, EnrollRoadmapRequest request) {
        if (progressRepository.existsByUserIdAndCareerTrackId(userId, request.getCareerTrackId())) {
            return getUserRoadmap(userId, request.getCareerTrackId());
        }

        CareerTrack track = trackRepository.findById(request.getCareerTrackId())
            .orElseThrow(() -> new RuntimeException("Career track not found"));

        List<RoadmapTopic> allTopics = topicRepository.findAllByCareerTrackId(track.getId());
        
        // First pass: save all progresses with intermediate statuses
        List<UserTopicProgress> savedProgresses = new ArrayList<>();
        
        Map<Long, String> skillIdToNameMap = skillRepository.findAll().stream()
            .filter(s -> s.getSkillName() != null)
            .collect(Collectors.toMap(Skill::getId, Skill::getSkillName, (a, b) -> a));

        List<UserSkill> userSkills = userSkillRepository.findByUserId(userId.longValue());
        
        for (RoadmapTopic topic : allTopics) {
            boolean isCompleted = false;

            // Check 1: UserSkill matches topic name
            boolean hasSkill = userSkills.stream().anyMatch(us -> {
                String name = skillIdToNameMap.get(us.getSkillId());
                return topic.getTopicName() != null && topic.getTopicName().equalsIgnoreCase(name) &&
                    ("COMPLETED".equalsIgnoreCase(us.getStatus()) || "Learned".equalsIgnoreCase(us.getStatus()));
            });

            if (hasSkill) {
                isCompleted = true;
            }

            // Check 2: College year >= 3 skips beginner/intermediate Foundation topics
            if (!isCompleted && request.getCollegeYear() != null && request.getCollegeYear() >= 3) {
                boolean isFoundation = "Foundation".equalsIgnoreCase(topic.getStage().getStageName()) || 
                    (topic.getStage().getStageOrder() != null && topic.getStage().getStageOrder() == 1);
                boolean isBeginnerOrInt = topic.getDifficulty() == Difficulty.BEGINNER || topic.getDifficulty() == Difficulty.INTERMEDIATE;
                if (isFoundation && isBeginnerOrInt) {
                    isCompleted = true;
                }
            }

            UserTopicProgress utp = UserTopicProgress.builder()
                .userId(userId)
                .topic(topic)
                .status(isCompleted ? TopicStatus.COMPLETED : TopicStatus.LOCKED)
                .assessmentPassed(isCompleted)
                .build();
            topicProgressRepository.save(utp);
            savedProgresses.add(utp);
        }

        // Second pass: resolve locks for non-completed topics
        for (UserTopicProgress utp : savedProgresses) {
            if (utp.getStatus() == TopicStatus.COMPLETED) {
                continue;
            }
            List<TopicDependency> deps = dependencyRepository.findByTopicId(utp.getTopic().getId());
            if (deps.isEmpty()) {
                utp.setStatus(TopicStatus.UNLOCKED);
                topicProgressRepository.save(utp);
            } else {
                boolean allPrereqsDone = true;
                for (TopicDependency dep : deps) {
                    RoadmapTopic prereq = dep.getPrerequisiteTopic();
                    boolean prereqCompleted = savedProgresses.stream()
                        .filter(p -> p.getTopic().getId().equals(prereq.getId()))
                        .map(p -> p.getStatus() == TopicStatus.COMPLETED)
                        .findFirst()
                        .orElse(false);
                    if (!prereqCompleted) {
                        allPrereqsDone = false;
                        break;
                    }
                }
                if (allPrereqsDone) {
                    utp.setStatus(TopicStatus.UNLOCKED);
                    topicProgressRepository.save(utp);
                }
            }
        }

        // Calculate overall progress percentage
        long total = allTopics.size();
        long completed = savedProgresses.stream().filter(p -> p.getStatus() == TopicStatus.COMPLETED).count();
        double progress = total > 0 ? (double) completed / total * 100.0 : 0.0;
        final double finalProgress = Math.round(progress * 10.0) / 10.0;

        // Calculate estimated completion date based on daily study hours and speed multiplier
        long remainingHours = savedProgresses.stream()
            .filter(p -> p.getStatus() != TopicStatus.COMPLETED)
            .mapToLong(p -> p.getTopic().getEstimatedHours() != null ? p.getTopic().getEstimatedHours() : 5)
            .sum();
        
        int dailyHours = request.getDailyStudyHours() != null ? request.getDailyStudyHours() : 2;
        double speedMultiplier = (request.getCollegeYear() != null && request.getCollegeYear() >= 3) ? 1.2 : 1.0;
        long daysNeeded = remainingHours > 0 ? (long) (remainingHours / (dailyHours * speedMultiplier)) + 1 : 0;
        LocalDate estimatedCompletion = LocalDate.now().plusDays(daysNeeded);

        UserRoadmapProgress urp = UserRoadmapProgress.builder()
            .userId(userId)
            .careerTrack(track)
            .overallProgressPercent(finalProgress)
            .startDate(LocalDate.now())
            .estimatedCompletionDate(estimatedCompletion)
            .status(finalProgress >= 100.0 ? RoadmapStatus.COMPLETED : RoadmapStatus.ACTIVE)
            .dailyStudyHours(dailyHours)
            .build();
        progressRepository.save(urp);

        return getUserRoadmap(userId, track.getId());
    }

    @Override
    public UserProgressDTO getUserRoadmap(Integer userId, Long trackId) {
        UserRoadmapProgress urp = progressRepository.findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("User not enrolled in this track"));

        CareerTrack track = urp.getCareerTrack();
        long totalTopics = topicRepository.countByCareerTrackId(trackId);
        long completedTopics = topicProgressRepository.countCompletedByUserIdAndTrackId(userId, trackId);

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
            .completedTopics(completedTopics)
            .totalTopics(totalTopics)
            .stages(trackDTO.getStages())
            .build();
    }

    @Override
    public List<UserProgressDTO> getAllUserRoadmaps(Integer userId) {
        return progressRepository.findByUserId(userId).stream()
            .map(urp -> getUserRoadmap(userId, urp.getCareerTrack().getId()))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void pauseRoadmap(Integer userId, Long trackId) {
        UserRoadmapProgress urp = progressRepository.findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("Roadmap progress not found"));
        urp.setStatus(RoadmapStatus.PAUSED);
        progressRepository.save(urp);
    }

    @Override
    @Transactional
    public void resumeRoadmap(Integer userId, Long trackId) {
        UserRoadmapProgress urp = progressRepository.findByUserIdAndCareerTrackId(userId, trackId)
            .orElseThrow(() -> new RuntimeException("Roadmap progress not found"));
        urp.setStatus(RoadmapStatus.ACTIVE);
        progressRepository.save(urp);
    }

    @Override
    public UserProgressDTO getMyRoadmap(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        String careerGoal = user.getCareerGoal();
        if (careerGoal == null || careerGoal.trim().isEmpty()) {
            return UserProgressDTO.builder()
                .noRoadmapAvailable(true)
                .isEnrolled(false)
                .userId(user.getId())
                .build();
        }

        // Find career track by name
        Optional<CareerTrack> trackOpt = trackRepository.findByName(careerGoal);
        if (trackOpt.isEmpty()) {
            return UserProgressDTO.builder()
                .noRoadmapAvailable(true)
                .isEnrolled(false)
                .userId(user.getId())
                .build();
        }

        CareerTrack track = trackOpt.get();

        // Check if user is enrolled
        Optional<UserRoadmapProgress> progressOpt = progressRepository.findByUserIdAndCareerTrackId(user.getId(), track.getId());
        if (progressOpt.isPresent()) {
            // User is enrolled
            UserProgressDTO dto = getUserRoadmap(user.getId(), track.getId());
            dto.setNoRoadmapAvailable(false);
            dto.setIsEnrolled(true);
            return dto;
        } else {
            // User is not enrolled
            CareerTrackDTO trackDTO = careerTrackService.getTrackWithProgress(track.getId(), null);
            return UserProgressDTO.builder()
                .noRoadmapAvailable(false)
                .isEnrolled(false)
                .userId(user.getId())
                .careerTrack(trackDTO)
                .stages(trackDTO.getStages())
                .build();
        }
    }
}
