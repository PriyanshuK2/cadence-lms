package com.cadence.lms.repository;

import com.cadence.lms.entity.LessonNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LessonNoteRepository extends JpaRepository<LessonNote, Long> {
    Optional<LessonNote> findByUserIdAndLessonId(Long userId, Long lessonId);
    List<LessonNote> findByUserIdOrderByUpdatedAtDesc(Long userId);
}
