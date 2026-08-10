package com.careerpath.student.choose.skills.services;



import java.util.List;

import com.careerpath.student.choose.skills.entity.Skill;
import com.careerpath.student.choose.skills.dto.UserSkillProgressDTO;

public interface SkillService {

    Skill addSkill(Skill skill);

    List<Skill> getAllSkills();

    List<UserSkillProgressDTO> getMySkills(String email);
}