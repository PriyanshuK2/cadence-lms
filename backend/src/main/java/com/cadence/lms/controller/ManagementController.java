package com.cadence.lms.controller;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.security.CustomUserDetails;
import com.cadence.lms.service.AdminService;
import com.cadence.lms.service.CourseService;
import com.cadence.lms.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ManagementController {

    private final CourseService courseService;
    private final QuizService quizService;
    private final AdminService adminService;

    public ManagementController(CourseService courseService, QuizService quizService, AdminService adminService) {
        this.courseService = courseService;
        this.quizService = quizService;
        this.adminService = adminService;
    }

    // --- Instructor Studio ---
    @GetMapping("/api/instructor/courses")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public List<CourseCardDto> instructorCourses(@AuthenticationPrincipal CustomUserDetails user) {
        return courseService.listInstructorCourses(user.getId(), user.getRole());
    }

    @PostMapping("/api/instructor/courses")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<CourseCardDto> createCourse(@Valid @RequestBody CreateCourseRequest request,
                                                      @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createCourse(user.getId(), request));
    }

    @PostMapping("/api/instructor/courses/{courseId}/modules")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ModuleSummaryDto> addModule(@PathVariable Long courseId,
                                                      @Valid @RequestBody CreateModuleRequest request,
                                                      @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.addModule(courseId, user.getId(), user.getRole(), request));
    }

    @PostMapping("/api/instructor/modules/{moduleId}/lessons")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<LessonSummaryDto> addLesson(@PathVariable Long moduleId,
                                                      @Valid @RequestBody CreateLessonRequest request,
                                                      @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.addLesson(moduleId, user.getId(), user.getRole(), request));
    }

    @PatchMapping("/api/instructor/courses/{courseId}/publish")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public CourseCardDto togglePublish(@PathVariable Long courseId,
                                       @RequestBody PublishToggleRequest request,
                                       @AuthenticationPrincipal CustomUserDetails user) {
        return courseService.togglePublish(courseId, user.getId(), user.getRole(), request.published());
    }

    @PostMapping("/api/instructor/quizzes")
    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<QuizSummaryDto> createQuiz(@Valid @RequestBody CreateQuizRequest request,
                                                     @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.createQuiz(user.getId(), user.getRole(), request));
    }

    // --- Admin Console ---
    @GetMapping("/api/admin/overview")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminOverviewDto adminOverview(@AuthenticationPrincipal CustomUserDetails user) {
        return adminService.getOverview(user.getId());
    }

    @GetMapping("/api/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDto> listUsers() {
        return adminService.listUsers();
    }

    @PatchMapping("/api/admin/users/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto updateUserRole(@PathVariable Long userId, @Valid @RequestBody RoleUpdateRequest request) {
        return adminService.updateUserRole(userId, request.role());
    }
}
