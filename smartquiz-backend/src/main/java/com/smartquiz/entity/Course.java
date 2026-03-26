package com.smartquiz.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "course")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Integer courseId;

    @Column(name = "course_name", nullable = false, unique = true, length = 100)
    private String courseName;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // One course has many subjects
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    private List<Subject> subjects;

    // One course has many users (students)
    @OneToMany(mappedBy = "course")
    private List<Users> users;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
