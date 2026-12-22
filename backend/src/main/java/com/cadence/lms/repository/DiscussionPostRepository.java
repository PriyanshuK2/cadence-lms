package com.cadence.lms.repository;

import com.cadence.lms.entity.DiscussionPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiscussionPostRepository extends JpaRepository<DiscussionPost, Long> {
    List<DiscussionPost> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
