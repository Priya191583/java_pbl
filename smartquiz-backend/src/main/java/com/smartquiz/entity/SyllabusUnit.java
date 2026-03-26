package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "syllabus_unit")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SyllabusUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "unit_id")
    private Integer unitId;

    @Column(name = "unit_number", nullable = false)
    private Integer unitNumber;

    @Column(name = "unit_title", nullable = false, length = 200)
    private String unitTitle;

    // Raw text of all topics inside this unit (used for NLP/TF-IDF)
    @Column(name = "topics_text", columnDefinition = "TEXT")
    private String topicsText;

    // Many units belong to one syllabus
    @ManyToOne
    @JoinColumn(name = "syllabus_id", nullable = false)
    private Syllabus syllabus;

    // One unit has many topics
    @OneToMany(mappedBy = "unit", cascade = CascadeType.ALL)
    private List<Topic> topics;
}
