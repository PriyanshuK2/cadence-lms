package com.cadence.lms.controller;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.security.CustomUserDetails;
import com.cadence.lms.service.LearningService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/learning")
public class LearningController {

    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/dashboard")
    public DashboardDto getDashboard(@AuthenticationPrincipal CustomUserDetails user) {
        return learningService.getDashboard(user.getId());
    }

    @GetMapping("/courses/{courseId}")
    public LearningWorkspaceDto getWorkspace(@PathVariable Long courseId,
                                             @RequestParam(required = false) Long lessonId,
                                             @AuthenticationPrincipal CustomUserDetails user) {
        return learningService.getWorkspace(user.getId(), courseId, lessonId);
    }

    @PutMapping("/lessons/{lessonId}/progress")
    public Map<String, Object> toggleProgress(@PathVariable Long lessonId,
                                              @RequestBody ProgressToggleRequest request,
                                              @AuthenticationPrincipal CustomUserDetails user) {
        return learningService.toggleLessonProgress(user.getId(), lessonId, request.completed());
    }

    @PutMapping("/lessons/{lessonId}/note")
    public Map<String, Object> saveNote(@PathVariable Long lessonId,
                                        @Valid @RequestBody NoteUpdateRequest request,
                                        @AuthenticationPrincipal CustomUserDetails user) {
        return learningService.saveNote(user.getId(), lessonId, request.content());
    }

    @PostMapping("/lessons/{lessonId}/bookmark")
    public Map<String, Object> toggleBookmark(@PathVariable Long lessonId,
                                              @AuthenticationPrincipal CustomUserDetails user) {
        return learningService.toggleBookmark(user.getId(), lessonId);
    }

    @GetMapping("/bookmarks")
    public List<BookmarkDto> listBookmarks(@AuthenticationPrincipal CustomUserDetails user) {
        return learningService.listBookmarks(user.getId());
    }
}
