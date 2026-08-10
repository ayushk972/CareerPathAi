package com.careerpath.student.choose.skills.services;

import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.repository.SkillRepository;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;
import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.dto.UserSkillProgressDTO;
import com.careerpath.student.choose.user.UserRepository;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.roadmap.repo.CareerTrackRepository;
import com.careerpath.student.choose.roadmap.entity.CareerTrack;

@Service
public class SkillServiceImpl implements SkillService {

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CareerTrackRepository careerTrackRepository;

    @Autowired
    private UserSkillRepository userSkillRepository;

    @Override
    public Skill addSkill(Skill skill) {
        return skillRepository.save(skill);
    }

    @Override
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    @Override
    public List<UserSkillProgressDTO> getMySkills(String email) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User not found"));

        String careerGoal = user.getCareerGoal();
        if (careerGoal == null || careerGoal.trim().isEmpty()) {
            return Collections.emptyList();
        }

        CareerTrack track = careerTrackRepository.findByName(careerGoal).orElse(null);
        if (track == null) {
            return Collections.emptyList();
        }

        List<Skill> trackSkills = skillRepository.findAllByCareerTrackId(track.getId());
        List<UserSkill> userSkills = userSkillRepository.findByUserId(Long.valueOf(user.getId()));

        java.util.Set<Long> trackSkillIds = trackSkills.stream()
            .map(Skill::getId)
            .collect(Collectors.toSet());

        java.util.Set<String> trackSkillNames = trackSkills.stream()
            .map(s -> s.getSkillName().toLowerCase())
            .collect(Collectors.toSet());

        List<UserSkillProgressDTO> dtos = trackSkills.stream()
            .map(skill -> {
                UserSkill matchingUserSkill = userSkills.stream()
                    .filter(us -> us.getSkillId().equals(skill.getId()))
                    .findFirst()
                    .orElse(null);

                return UserSkillProgressDTO.builder()
                    .id(skill.getId())
                    .skillName(skill.getSkillName())
                    .category(skill.getCategory())
                    .userSkillId(matchingUserSkill != null ? matchingUserSkill.getId() : null)
                    .status(matchingUserSkill != null ? matchingUserSkill.getStatus() : null)
                    .build();
            })
            .collect(Collectors.toList());

        for (UserSkill us : userSkills) {
            if (!trackSkillIds.contains(us.getSkillId())) {
                Skill skill = skillRepository.findById(us.getSkillId()).orElse(null);
                if (skill != null && !trackSkillNames.contains(skill.getSkillName().toLowerCase())) {
                    dtos.add(UserSkillProgressDTO.builder()
                        .id(skill.getId())
                        .skillName(skill.getSkillName())
                        .category(skill.getCategory())
                        .userSkillId(us.getId())
                        .status(us.getStatus())
                        .build());
                }
            }
        }

        return dtos;
    }
}