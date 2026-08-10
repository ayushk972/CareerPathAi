package com.careerpath.student.choose.roadmap.dto;

import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QuizQuestionDTO {
    private Integer questionIndex;
    private String questionText;
    private List<String> options;
}
