package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.*;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.CareerTrackService;
import com.careerpath.student.choose.roadmap.service.ProjectUnlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CareerTrackServiceImpl implements CareerTrackService {

    private final CareerTrackRepository careerTrackRepository;
    private final RoadmapStageRepository stageRepository;
    private final RoadmapTopicRepository topicRepository;
    private final LearningResourceRepository resourceRepository;
    private final UserTopicProgressRepository userTopicProgressRepository;
    private final ProjectUnlockService projectUnlockService;

    @Override
    public List<CareerTrackDTO> getAllTracks() {
        return careerTrackRepository.findAll().stream()
            .map(track -> CareerTrackDTO.builder()
                .id(track.getId())
                .name(track.getName())
                .description(track.getDescription())
                .icon(track.getIcon())
                .estimatedDurationMonths(track.getEstimatedDurationMonths())
                .demandLevel(track.getDemandLevel() != null ? track.getDemandLevel().name() : null)
                .totalTopics(topicRepository.countByCareerTrackId(track.getId()))
                .totalProjects(0L)
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public CareerTrackDTO getTrackById(Long id) {
        CareerTrack track = careerTrackRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Career track not found with id: " + id));
        return mapToDTO(track);
    }

    @Override
    public CareerTrackDTO getTrackWithProgress(Long trackId, Integer userId) {
        CareerTrack track = careerTrackRepository.findById(trackId)
            .orElseThrow(() -> new RuntimeException("Career track not found with id: " + trackId));
        CareerTrackDTO dto = mapToDTO(track);
        List<RoadmapStageDTO> stages = stageRepository
            .findByCareerTrackIdOrderByStageOrderAsc(trackId).stream()
            .map(stage -> buildStageDTO(stage, userId))
            .collect(Collectors.toList());
        dto.setStages(stages);
        return dto;
    }

    @Override
    public List<RoadmapTopicDTO> getTopicsByTrack(Long trackId, Integer userId) {
        return topicRepository.findAllByCareerTrackId(trackId).stream()
            .map(topic -> buildTopicDTO(topic, userId))
            .collect(Collectors.toList());
    }

    @Override
    public List<ProjectUnlockDTO> getProjectsByTrack(Long trackId, Integer userId) {
        return projectUnlockService.getProjectsForTrack(userId, trackId);
    }

    @Override
    public List<LearningResourceDTO> getResourcesByTrack(Long trackId) {
        List<RoadmapTopic> topics = topicRepository.findAllByCareerTrackId(trackId);
        return topics.stream()
            .flatMap(topic -> resourceRepository.findByTopicId(topic.getId()).stream())
            .map(this::mapResourceToDTO)
            .collect(Collectors.toList());
    }

    private CareerTrackDTO mapToDTO(CareerTrack track) {
        return CareerTrackDTO.builder()
            .id(track.getId())
            .name(track.getName())
            .description(track.getDescription())
            .icon(track.getIcon())
            .estimatedDurationMonths(track.getEstimatedDurationMonths())
            .demandLevel(track.getDemandLevel() != null ? track.getDemandLevel().name() : null)
            .totalTopics(topicRepository.countByCareerTrackId(track.getId()))
            .build();
    }

    public RoadmapStageDTO buildStageDTO(RoadmapStage stage, Integer userId) {
        List<RoadmapTopic> topics = topicRepository.findByStageIdOrderByDisplayOrderAsc(stage.getId());
        long completed = userId != null
            ? userTopicProgressRepository.countCompletedByUserIdAndStageId(userId, stage.getId())
            : 0L;
        long total = topics.size();
        double progress = total > 0 ? (double) completed / total * 100 : 0.0;

        List<RoadmapTopicDTO> topicDTOs = topics.stream()
            .map(t -> buildTopicDTO(t, userId))
            .collect(Collectors.toList());

        return RoadmapStageDTO.builder()
            .id(stage.getId())
            .stageName(stage.getStageName())
            .stageOrder(stage.getStageOrder())
            .description(stage.getDescription())
            .topics(topicDTOs)
            .completedTopics(completed)
            .totalTopics(total)
            .progressPercent(Math.round(progress * 10.0) / 10.0)
            .build();
    }

    RoadmapTopicDTO buildTopicDTO(RoadmapTopic topic, Integer userId) {
        UserTopicProgress utp = userId != null
            ? userTopicProgressRepository.findByUserIdAndTopicId(userId, topic.getId()).orElse(null)
            : null;

        List<String> prerequisites = topic.getDependencies().stream()
            .map(dep -> dep.getPrerequisiteTopic().getTopicName())
            .collect(Collectors.toList());

        List<LearningResourceDTO> resources = resourceRepository.findByTopicId(topic.getId()).stream()
            .map(this::mapResourceToDTO)
            .collect(Collectors.toList());

        List<String> missingPrereqs = new ArrayList<>();
        boolean isLocked = false;
        
        if (userId != null) {
            for (TopicDependency dep : topic.getDependencies()) {
                RoadmapTopic prereq = dep.getPrerequisiteTopic();
                boolean completed = userTopicProgressRepository.findByUserIdAndTopicId(userId, prereq.getId())
                    .map(progress -> progress.getStatus() == TopicStatus.COMPLETED)
                    .orElse(false);
                if (!completed) {
                    isLocked = true;
                    missingPrereqs.add(prereq.getTopicName());
                }
            }
        } else {
            isLocked = !topic.getDependencies().isEmpty();
            for (TopicDependency dep : topic.getDependencies()) {
                missingPrereqs.add(dep.getPrerequisiteTopic().getTopicName());
            }
        }

        return RoadmapTopicDTO.builder()
            .id(topic.getId())
            .topicName(topic.getTopicName())
            .description(topic.getDescription())
            .estimatedHours(topic.getEstimatedHours())
            .difficulty(topic.getDifficulty() != null ? topic.getDifficulty().name() : null)
            .displayOrder(topic.getDisplayOrder())
            .status(utp != null ? utp.getStatus().name() : (isLocked ? TopicStatus.LOCKED.name() : TopicStatus.UNLOCKED.name()))
            .assessmentPassed(utp != null ? utp.getAssessmentPassed() : false)
            .assessmentScore(utp != null ? utp.getAssessmentScore() : null)
            .prerequisites(prerequisites)
            .resources(resources)
            .isLocked(isLocked)
            .missingPrerequisites(missingPrereqs)
            .build();
    }

    private LearningResourceDTO mapResourceToDTO(LearningResource r) {
        return LearningResourceDTO.builder()
            .id(r.getId())
            .title(r.getTitle())
            .type(r.getType() != null ? r.getType().name() : null)
            .url(r.getUrl())
            .duration(r.getDuration())
            .difficulty(r.getDifficulty() != null ? r.getDifficulty().name() : null)
            .isFree(r.getIsFree())
            .platform(r.getPlatform())
            .build();
    }
}
