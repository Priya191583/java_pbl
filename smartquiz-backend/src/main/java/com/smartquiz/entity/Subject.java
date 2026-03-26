package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
    name = "subject",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"subject_name", "course_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subject_id")
    private Integer subjectId;

    @Column(name = "subject_name", nullable = false, length = 150)
    private String subjectName;

    @Column(name = "subject_code", nullable = false, unique = true, length = 50)
    private String subjectCode;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Many subjects belong to one course
    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    // One subject has many question papers
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL)
    private List<QuestionPaper> questionPapers;

    // One subject has many questions
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL)
    private List<Question> questions;

    // One subject has one syllabus
    @OneToOne(mappedBy = "subject", cascade = CascadeType.ALL)
    private Syllabus syllabus;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
