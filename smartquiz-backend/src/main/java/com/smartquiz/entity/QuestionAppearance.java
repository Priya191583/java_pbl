package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "question_appearance",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"question_id", "paper_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionAppearance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "appearance_id")
    private Integer appearanceId;

    // Position of this question in the paper (Q1, Q2...)
    @Column(name = "question_number", nullable = false)
    private Integer questionNumber;

    // Many appearances link to one question
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Many appearances link to one paper
    @ManyToOne
    @JoinColumn(name = "paper_id", nullable = false)
    private QuestionPaper questionPaper;
}
