package com.smartquiz.entity;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "question")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "question_id")
    private Integer questionId;

    // Full original question text from PYQ
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    // Cleaned/lowercased text used for TF-IDF NLP comparison
    @Column(name = "normalized_text", columnDefinition = "TEXT")
    private String normalizedText;

    // Answer to this question (filled by admin)
    @Column(name = "answer", columnDefinition = "TEXT")
    private String answer;

    // Detailed explanation for the answer
    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    // How many times this question appeared across all papers
    @Column(name = "frequency", columnDefinition = "INT DEFAULT 1")
    @Builder.Default
    private Integer frequency = 1;

    // Soft delete — false means hidden from students
    @Column(name = "is_active", columnDefinition = "BOOLEAN DEFAULT TRUE")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Many questions belong to one subject
    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    // One question maps to many COs (via co_question_map)
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private List<CoQuestionMap> coMappings;

    // One question appeared in many papers
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private List<QuestionAppearance> appearances;

    // One question has many topic tags
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private List<QuestionTopic> questionTopics;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
