package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "question_topic",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"question_id", "topic_id"})
    }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionTopic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // Many question-topic links belong to one question
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    // Many question-topic links belong to one topic
    @ManyToOne
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;
}
