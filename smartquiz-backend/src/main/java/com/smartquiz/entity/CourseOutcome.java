package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "course_outcome")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseOutcome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "co_id")
    private Integer coId;

    // e.g. CO1, CO2, CO3
    @Column(name = "co_code", nullable = false, length = 20)
    private String coCode;

    // e.g. "Student will be able to explain sorting algorithms"
    @Column(name = "co_statement", nullable = false, columnDefinition = "TEXT")
    private String coStatement;

    // Many COs belong to one syllabus
    @ManyToOne
    @JoinColumn(name = "syllabus_id", nullable = false)
    private Syllabus syllabus;

    // One CO maps to many questions (via co_question_map)
    @OneToMany(mappedBy = "courseOutcome", cascade = CascadeType.ALL)
    private List<CoQuestionMap> questionMappings;

    // One CO can appear in many quiz attempts
    @OneToMany(mappedBy = "courseOutcome")
    private List<QuizAttempt> quizAttempts;
}
