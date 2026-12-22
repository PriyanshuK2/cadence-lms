package com.cadence.lms.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "certificates", uniqueConstraints = {
    @UniqueConstraint(name = "uk_certificate_user_course", columnNames = {"user_id", "course_id"}),
    @UniqueConstraint(name = "uk_certificate_code", columnNames = "certificateCode")
})
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String certificateCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private int finalQuizScore;

    @Column(nullable = false, updatable = false)
    private Instant issuedAt = Instant.now();

    public Certificate() {}

    public Certificate(String certificateCode, User user, Course course, int finalQuizScore) {
        this.certificateCode = certificateCode;
        this.user = user;
        this.course = course;
        this.finalQuizScore = finalQuizScore;
        this.issuedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getCertificateCode() { return certificateCode; }
    public User getUser() { return user; }
    public Course getCourse() { return course; }
    public int getFinalQuizScore() { return finalQuizScore; }
    public Instant getIssuedAt() { return issuedAt; }
}
