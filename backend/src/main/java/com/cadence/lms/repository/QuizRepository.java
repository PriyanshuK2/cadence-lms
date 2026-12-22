package com.cadence.lms.repository;

import com.cadence.lms.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    List<Quiz> findByCourseIdAndPublishedTrueOrderByIdAsc(Long courseId);
    List<Quiz> findByPublishedTrueOrderByIdAsc();
    List<Quiz> findByCourseIdOrderByIdAsc(Long courseId);
}
