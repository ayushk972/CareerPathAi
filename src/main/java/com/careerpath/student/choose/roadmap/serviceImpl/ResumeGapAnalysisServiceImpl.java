package com.careerpath.student.choose.roadmap.serviceImpl;

import com.careerpath.student.choose.roadmap.dto.GapAnalysisDTO;
import com.careerpath.student.choose.roadmap.entity.RoadmapProject;
import com.careerpath.student.choose.roadmap.entity.RoadmapTopic;
import com.careerpath.student.choose.roadmap.repo.CareerTrackRepository;
import com.careerpath.student.choose.roadmap.repo.RoadmapProjectRepository;
import com.careerpath.student.choose.roadmap.repo.RoadmapTopicRepository;
import com.careerpath.student.choose.roadmap.service.ResumeGapAnalysisService;
import com.careerpath.student.choose.resume.entity.Resume;
import com.careerpath.student.choose.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeGapAnalysisServiceImpl implements ResumeGapAnalysisService {

    private final CareerTrackRepository trackRepository;
    private final RoadmapTopicRepository topicRepository;
    private final RoadmapProjectRepository projectRepository;
    private final ResumeRepository resumeRepository;

    @Override
    public GapAnalysisDTO analyzeGap(Integer userId, Long trackId) {
        String trackName = trackRepository.findById(trackId)
            .map(t -> t.getName())
            .orElse("Unknown Track");

        // Required skills = all topic names in the target track
        List<RoadmapTopic> trackTopics = topicRepository.findAllByCareerTrackId(trackId);
        List<String> required = trackTopics.stream()
            .map(RoadmapTopic::getTopicName)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());

        // Get user resume
        Optional<Resume> resumeOpt = Optional.ofNullable(resumeRepository.findTopByUserIdOrderByUploadedAtDesc(userId.longValue()));
        List<String> resumeSkills = new ArrayList<>();
        String resumeFeedback = "";
        String resumeFileName = "";

        if (resumeOpt.isPresent()) {
            Resume resume = resumeOpt.get();
            resumeFeedback = resume.getFeedback() != null ? resume.getFeedback() : "";
            resumeFileName = resume.getFileName() != null ? resume.getFileName() : "";
            if (resume.getPresentSkills() != null && !resume.getPresentSkills().trim().isEmpty()) {
                resumeSkills = Arrays.stream(resume.getPresentSkills().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            }
        }

        // Compare resume-extracted skills against required skills
        final List<String> finalResumeSkills = resumeSkills;
        List<String> matched = required.stream()
            .filter(req -> finalResumeSkills.stream().anyMatch(rs -> rs.equalsIgnoreCase(req)))
            .collect(Collectors.toList());

        List<String> missing = required.stream()
            .filter(req -> matched.stream().noneMatch(m -> m.equalsIgnoreCase(req)))
            .collect(Collectors.toList());

        double gapPct = required.isEmpty() ? 0.0 :
            Math.round((double) missing.size() / required.size() * 1000.0) / 10.0;

        // Evaluate missing projects: projects in this track that require any missing skill
        List<RoadmapProject> trackProjects = projectRepository.findByCareerTrackId(trackId);
        List<String> missingProjects = new ArrayList<>();
        for (RoadmapProject project : trackProjects) {
            boolean isMissing = project.getRequiredTopics().stream().anyMatch(reqTopic -> 
                missing.stream().anyMatch(ms -> ms.equalsIgnoreCase(reqTopic.getTopicName()))
            );
            if (isMissing || project.getRequiredTopics().isEmpty()) {
                missingProjects.add(project.getTitle() + " (Requires: " + 
                    project.getRequiredTopics().stream().map(RoadmapTopic::getTopicName).collect(Collectors.joining(", ")) + ")");
            }
        }

        // Get certifications for track and filter out any mentioned in the resume
        List<String> allCerts = getCertificationsForTrack(trackName);
        final String combinedText = (resumeFeedback + " " + resumeFileName).toLowerCase();
        List<String> recommendedCertifications = allCerts.stream()
            .filter(cert -> !combinedText.contains(cert.toLowerCase()))
            .collect(Collectors.toList());

        List<String> recommendedTopics = missing.stream().limit(10).collect(Collectors.toList());

        return GapAnalysisDTO.builder()
            .careerTrack(trackName)
            .requiredSkills(required)
            .userSkills(matched) // The matched skills found in their resume
            .missingSkills(missing)
            .missingProjects(missingProjects)
            .recommendedCertifications(recommendedCertifications)
            .recommendedTopics(recommendedTopics)
            .gapPercentage(gapPct)
            .build();
    }

    private List<String> getCertificationsForTrack(String trackName) {
        Map<String, List<String>> certMap = new HashMap<>();
        certMap.put("Java Full Stack", List.of("Oracle Java SE Certification", "Spring Professional Certification"));
        certMap.put("DevOps Engineer", List.of("AWS DevOps Engineer", "CKA (Kubernetes)", "Docker Certified Associate"));
        certMap.put("Cloud Engineer", List.of("AWS Solutions Architect", "GCP Associate Cloud Engineer"));
        certMap.put("Data Scientist", List.of("Google Data Analytics", "IBM Data Science Professional"));
        certMap.put("Cybersecurity Engineer", List.of("CompTIA Security+", "CEH", "CISSP"));
        return certMap.getOrDefault(trackName, List.of("Relevant Certification for " + trackName));
    }
}
