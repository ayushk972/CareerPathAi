package com.careerpath.student.choose.roadmap.dto;

import com.careerpath.student.choose.roadmap.entity.AssessmentType;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentResponseDTO {
    private Long id;
    private Long topicId;
    private String title;
    private String description;
    private AssessmentType type;
    private Integer passingScore;
    private Integer totalQuestions;
    private List<QuizQuestionDTO> quizQuestions;
    private String codingProblemDescription;
}
