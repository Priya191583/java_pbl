package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "co_question_map",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"question_id", "co_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoQuestionMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Score from TF-IDF cosine similarity (0.0 to 1.0)
    // Higher score = question is more relevant to this CO
    @Column(name = "similarity_score", nullable = false)
    private Float similarityScore;

    // Many mappings link to one question
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Many mappings link to one course outcome
    @ManyToOne
    @JoinColumn(name = "co_id", nullable = false)
    private CourseOutcome courseOutcome;
}
