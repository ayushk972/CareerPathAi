package com.careerpath.student.choose.skills.services;



import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.careerpath.student.choose.skills.entity.UserSkill;
import com.careerpath.student.choose.skills.repository.UserSkillRepository;

@Service
public class UserSkillServiceImpl implements UserSkillService {

    @Autowired
    private UserSkillRepository userSkillRepository;

    @Override
    public UserSkill addUserSkill(UserSkill userSkill) {
        return userSkillRepository.save(userSkill);
    }

    @Override
    public List<UserSkill> getAllUserSkills() {
        return userSkillRepository.findAll();
    }

    @Override
    public List<UserSkill> getUserSkillsByUserId(Long userId) {
        return userSkillRepository.findByUserId(userId);
    }
    
    @Override
    public UserSkill updateStatus(Long id, String status) {

        UserSkill userSkill = userSkillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User Skill Not Found"));

        userSkill.setStatus(status);

        return userSkillRepository.save(userSkill);
    }
}
