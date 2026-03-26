package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
    name = "question_paper",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"subject_id", "exam_year", "exam_type"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "paper_id")
    private Integer paperId;

    @Column(name = "exam_year", nullable = false)
    private Integer examYear;

    // e.g. "MID-SEM", "END-SEM", "SUPPLEMENTARY"
    @Column(name = "exam_type", length = 50)
    private String examType;

    @Column(name = "paper_pdf_path", length = 255)
    private String paperPdfPath;

    @Column(name = "answer_key_pdf_path", length = 255)
    private String answerKeyPdfPath;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    // Many papers belong to one subject
    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    // One paper links to the syllabus for CO matching
    @ManyToOne
    @JoinColumn(name = "syllabus_id")
    private Syllabus syllabus;

    // One paper has many question appearances
    @OneToMany(mappedBy = "questionPaper", cascade = CascadeType.ALL)
    private List<QuestionAppearance> appearances;

    @PrePersist
    public void prePersist() {
        this.uploadedAt = LocalDateTime.now();
    }
}
