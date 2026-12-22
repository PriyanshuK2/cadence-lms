package com.cadence.lms.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lesson_notes", uniqueConstraints = {
    @UniqueConstraint(name = "uk_lesson_note_user_lesson", columnNames = {"user_id", "lesson_id"})
})
public class LessonNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    public LessonNote() {}

    public LessonNote(User user, Lesson lesson, String content) {
        this.user = user;
        this.lesson = lesson;
        this.content = content;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Lesson getLesson() { return lesson; }
    public String getContent() { return content; }
    public void setContent(String content) {
        this.content = content;
        this.updatedAt = Instant.now();
    }
    public Instant getUpdatedAt() { return updatedAt; }
}
