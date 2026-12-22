package com.cadence.lms.controller;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.security.CustomUserDetails;
import com.cadence.lms.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public List<QuizSummaryDto> listQuizzes(@AuthenticationPrincipal CustomUserDetails user) {
        return quizService.listAllQuizzes(user.getId());
    }

    @GetMapping("/attempts")
    public List<QuizAttemptSummaryDto> listAttempts(@AuthenticationPrincipal CustomUserDetails user) {
        return quizService.listUserAttempts(user.getId());
    }

    @GetMapping("/{quizId}")
    public QuizTakeDto getQuiz(@PathVariable Long quizId) {
        return quizService.getQuizForTaking(quizId);
    }

    @PostMapping("/{quizId}/submit")
    public QuizAttemptResultDto submitQuiz(@PathVariable Long quizId,
                                           @Valid @RequestBody QuizSubmitRequest request,
                                           @AuthenticationPrincipal CustomUserDetails user) {
        return quizService.submitQuiz(user.getId(), quizId, request);
    }
}
