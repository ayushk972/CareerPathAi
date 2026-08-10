package com.careerpath.student.choose.skills.services;


import java.util.List;

import com.careerpath.student.choose.skills.entity.UserSkill;

public interface UserSkillService {

    UserSkill addUserSkill(UserSkill userSkill);

    List<UserSkill> getAllUserSkills();

    List<UserSkill> getUserSkillsByUserId(Long userId);
    
    UserSkill updateStatus(Long id, String status);
}