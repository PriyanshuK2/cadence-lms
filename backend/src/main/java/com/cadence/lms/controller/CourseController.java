package com.cadence.lms.controller;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.security.CustomUserDetails;
import com.cadence.lms.service.CourseService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseCardDto> listCourses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String level,
            @AuthenticationPrincipal CustomUserDetails user) {
        return courseService.listPublishedCourses(search, category, level, user != null ? user.getId() : null);
    }

    @GetMapping("/{courseId}")
    public CourseDetailDto getCourse(@PathVariable Long courseId,
                                     @AuthenticationPrincipal CustomUserDetails user) {
        return courseService.getCourseDetail(courseId, user != null ? user.getId() : null);
    }

    @PostMapping("/{courseId}/enroll")
    public Map<String, Object> enroll(@PathVariable Long courseId,
                                      @AuthenticationPrincipal CustomUserDetails user) {
        var enrollment = courseService.enroll(user.getId(), courseId);
        return Map.of(
                "enrolled", true,
                "courseId", courseId,
                "progressPercent", enrollment.getProgressPercent(),
                "lastLessonId", enrollment.getLastLessonId() == null ? 0 : enrollment.getLastLessonId()
        );
    }
}
