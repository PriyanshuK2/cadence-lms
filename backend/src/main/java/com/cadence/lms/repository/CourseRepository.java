package com.cadence.lms.repository;

import com.cadence.lms.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByPublishedTrueOrderByCreatedAtDesc();
    List<Course> findAllByOrderByCreatedAtDesc();
    List<Course> findByInstructorIdOrderByCreatedAtDesc(Long instructorId);
    Optional<Course> findBySlug(String slug);
    boolean existsBySlug(String slug);
}
