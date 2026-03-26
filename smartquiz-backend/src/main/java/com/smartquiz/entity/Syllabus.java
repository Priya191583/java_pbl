package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "syllabus")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Syllabus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "syllabus_id")
    private Integer syllabusId;

    @Column(name = "file_path", nullable = false, length = 255)
    private String filePath;

    @Column(name = "academic_year", length = 20)
    private String academicYear;

    @Column(name = "uploaded_at", updatable = false)
    private LocalDateTime uploadedAt;

    // One syllabus belongs to one subject
    @OneToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    // One syllabus has many units
    @OneToMany(mappedBy = "syllabus", cascade = CascadeType.ALL)
    private List<SyllabusUnit> units;

    // One syllabus has many course outcomes
    @OneToMany(mappedBy = "syllabus", cascade = CascadeType.ALL)
    private List<CourseOutcome> courseOutcomes;

    @PrePersist
    public void prePersist() {
        this.uploadedAt = LocalDateTime.now();
    }
}
