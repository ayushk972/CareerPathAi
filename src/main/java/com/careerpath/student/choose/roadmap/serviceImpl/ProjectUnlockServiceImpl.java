package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.ProjectUnlockDTO;
import com.careerpath.student.choose.roadmap.entity.*;
import com.careerpath.student.choose.roadmap.repo.*;
import com.careerpath.student.choose.roadmap.service.ProjectUnlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectUnlockServiceImpl implements ProjectUnlockService {

    private final RoadmapProjectRepository projectRepository;
    private final UserTopicProgressRepository topicProgressRepository;
    private final CareerTrackRepository careerTrackRepository;

    @Override
    public List<ProjectUnlockDTO> getProjectsForTrack(Integer userId, Long trackId) {
        return projectRepository.findByCareerTrackId(trackId).stream()
            .map(project -> buildProjectUnlockDTO(userId, project))
            .collect(Collectors.toList());
    }

    @Override
    public ProjectUnlockDTO checkProjectUnlock(Integer userId, Long projectId) {
        RoadmapProject project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project not found"));
        return buildProjectUnlockDTO(userId, project);
    }

    @Override
    public List<ProjectUnlockDTO> getUnlockedProjects(Integer userId, Long trackId) {
        return getProjectsForTrack(userId, trackId).stream()
            .filter(ProjectUnlockDTO::getIsUnlocked)
            .collect(Collectors.toList());
    }

    @Override
    public List<ProjectUnlockDTO> getProjectsByTrackNameOrId(Integer userId, String careerTrack) {
        CareerTrack track = null;
        try {
            Long trackId = Long.parseLong(careerTrack);
            track = careerTrackRepository.findById(trackId).orElse(null);
        } catch (NumberFormatException e) {
            track = careerTrackRepository.findByName(careerTrack).orElse(null);
        }

        if (track == null) {
            throw new RuntimeException("Career track not found with identifier: " + careerTrack);
        }

        return getProjectsForTrack(userId, track.getId());
    }

    private ProjectUnlockDTO buildProjectUnlockDTO(Integer userId, RoadmapProject project) {
        List<String> missing = new ArrayList<>();
        List<String> completed = new ArrayList<>();

        for (RoadmapTopic required : project.getRequiredTopics()) {
            boolean isCompleted = topicProgressRepository
                .findByUserIdAndTopicId(userId, required.getId())
                .map(utp -> utp.getStatus() == TopicStatus.COMPLETED)
                .orElse(false);
            if (isCompleted) {
                completed.add(required.getTopicName());
            } else {
                missing.add(required.getTopicName());
            }
        }

        int total = project.getRequiredTopics().size();
        int completedCount = completed.size();
        int completionPct = total > 0 ? (completedCount * 100 / total) : 100;
        boolean unlocked = missing.isEmpty();

        return ProjectUnlockDTO.builder()
            .projectId(project.getId())
            .title(project.getTitle())
            .description(project.getDescription())
            .difficulty(project.getDifficulty() != null ? project.getDifficulty().name() : null)
            .githubReference(project.getGithubReference())
            .expectedDuration(project.getExpectedDuration())
            .isUnlocked(unlocked)
            .isLocked(!unlocked)
            .missingPrerequisites(missing)
            .missingTopics(missing) // Phase 6 field
            .missingRequirements(missing)
            .completedRequirements(completed)
            .completionPercentage(completionPct)
            .build();
    }
}
