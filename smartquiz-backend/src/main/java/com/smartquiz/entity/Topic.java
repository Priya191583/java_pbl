package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "topic")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "topic_id")
    private Integer topicId;

    @Column(name = "topic_name", nullable = false, unique = true, length = 100)
    private String topicName;

    // How many times this topic appeared across all PYQs
    @Column(name = "frequency_count", columnDefinition = "INT DEFAULT 0")
    @Builder.Default
    private Integer frequencyCount = 0;

    // Many topics belong to one syllabus unit
    @ManyToOne
    @JoinColumn(name = "unit_id")
    private SyllabusUnit unit;

    // Many-to-many with Question via question_topic table
    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL)
    private List<QuestionTopic> questionTopics;
}
