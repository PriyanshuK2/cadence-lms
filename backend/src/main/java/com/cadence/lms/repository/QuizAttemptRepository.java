package com.cadence.lms.repository;

import com.cadence.lms.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUserIdOrderBySubmittedAtDesc(Long userId);
    List<QuizAttempt> findByUserIdAndQuizIdOrderBySubmittedAtDesc(Long userId, Long quizId);
    List<QuizAttempt> findByUserIdAndQuizCourseIdOrderBySubmittedAtDesc(Long userId, Long courseId);
}
