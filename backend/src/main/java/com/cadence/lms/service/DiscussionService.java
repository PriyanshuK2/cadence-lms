package com.cadence.lms.service;

import com.cadence.lms.dto.LmsDtos.CreateDiscussionRequest;
import com.cadence.lms.dto.LmsDtos.DiscussionPostDto;
import com.cadence.lms.entity.Course;
import com.cadence.lms.entity.DiscussionPost;
import com.cadence.lms.entity.User;
import com.cadence.lms.exception.ApiException;
import com.cadence.lms.repository.CourseRepository;
import com.cadence.lms.repository.DiscussionPostRepository;
import com.cadence.lms.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DiscussionService {

    private final DiscussionPostRepository postRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public DiscussionService(DiscussionPostRepository postRepository,
                             CourseRepository courseRepository,
                             UserRepository userRepository) {
        this.postRepository = postRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<DiscussionPostDto> listByCourse(Long courseId) {
        return postRepository.findByCourseIdOrderByCreatedAtDesc(courseId).stream()
                .map(p -> new DiscussionPostDto(
                        p.getId(),
                        p.getCourse().getId(),
                        p.getAuthor().getFullName(),
                        p.getAuthor().getRole(),
                        p.getTitle(),
                        p.getBody(),
                        p.getCreatedAt()
                )).toList();
    }

    @Transactional
    public DiscussionPostDto createPost(Long courseId, Long authorId, CreateDiscussionRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        DiscussionPost post = postRepository.save(new DiscussionPost(course, author, request.title().trim(), request.body().trim()));
        return new DiscussionPostDto(
                post.getId(), course.getId(), author.getFullName(), author.getRole(),
                post.getTitle(), post.getBody(), post.getCreatedAt()
        );
    }
}
