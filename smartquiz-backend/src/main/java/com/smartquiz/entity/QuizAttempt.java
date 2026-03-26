package com.smartquiz.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "quiz_attempt")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attempt_id")
    private Integer attemptId;

    // How many questions student got right
    @Column(name = "score", columnDefinition = "INT DEFAULT 0")
    @Builder.Default
    private Integer score = 0;

    // Total questions in this quiz
    @Column(name = "total_questions", nullable = false)
    private Integer totalQuestions;

    @Column(name = "attempted_at", updatable = false)
    private LocalDateTime attemptedAt;

    // Many attempts belong to one user
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    // Quiz was for which subject
    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    // Quiz was focused on which Course Outcome (optional)
    @ManyToOne
    @JoinColumn(name = "co_id")
    private CourseOutcome courseOutcome;

    @PrePersist
    public void prePersist() {
        this.attemptedAt = LocalDateTime.now();
    }
}
