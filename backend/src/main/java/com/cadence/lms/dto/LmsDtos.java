package com.cadence.lms.dto;

import com.cadence.lms.entity.Role;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class LmsDtos {
    private LmsDtos() {}

    // --- Auth ---
    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 6, max = 100) String password,
            Role role // Optional: defaults to STUDENT; ADMIN cannot be self-assigned
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record ProfileUpdateRequest(
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @Size(max = 240) String headline,
            @Size(max = 1000) String bio
    ) {}

    public record UserDto(
            Long id,
            String fullName,
            String email,
            Role role,
            String headline,
            String bio,
            boolean active,
            Instant createdAt
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            long expiresInMs,
            UserDto user
    ) {}

    // --- Courses ---
    public record CourseCardDto(
            Long id,
            String title,
            String slug,
            String summary,
            String category,
            String level,
            String thumbnailUrl,
            int estimatedHours,
            double rating,
            String instructorName,
            int moduleCount,
            int lessonCount,
            int quizCount,
            long enrollmentCount,
            boolean published,
            boolean enrolled,
            int progressPercent
    ) {}

    public record LessonSummaryDto(
            Long id,
            String title,
            String contentType,
            int durationMinutes,
            int orderIndex,
            boolean completed,
            boolean bookmarked
    ) {}

    public record ModuleSummaryDto(
            Long id,
            String title,
            String description,
            int orderIndex,
            List<LessonSummaryDto> lessons
    ) {}

    public record QuizSummaryDto(
            Long id,
            Long courseId,
            String courseTitle,
            String courseCategory,
            String title,
            String description,
            int passingScorePercent,
            int timeLimitMinutes,
            int questionCount,
            Integer bestScorePercent,
            boolean passed,
            int attemptCount
    ) {}

    public record CourseDetailDto(
            Long id,
            String title,
            String slug,
            String summary,
            String description,
            String category,
            String level,
            String thumbnailUrl,
            int estimatedHours,
            double rating,
            List<String> learningOutcomes,
            String instructorName,
            String instructorHeadline,
            String instructorBio,
            long enrollmentCount,
            boolean published,
            boolean enrolled,
            int progressPercent,
            Long resumeLessonId,
            int completedLessons,
            int totalLessons,
            List<ModuleSummaryDto> modules,
            List<QuizSummaryDto> quizzes,
            boolean certificateEligible,
            String certificateCode
    ) {}

    public record CreateCourseRequest(
            @NotBlank @Size(min = 3, max = 180) String title,
            @NotBlank @Size(min = 10, max = 400) String summary,
            @NotBlank @Size(min = 20) String description,
            @NotBlank String category,
            @NotBlank String level,
            @Min(1) @Max(200) int estimatedHours,
            String thumbnailUrl,
            String learningOutcomes,
            boolean published
    ) {}

    public record CreateModuleRequest(
            @NotBlank @Size(max = 180) String title,
            @Size(max = 400) String description
    ) {}

    public record CreateLessonRequest(
            @NotBlank @Size(max = 200) String title,
            @NotBlank String contentType,
            @Min(1) @Max(300) int durationMinutes,
            String videoUrl,
            @NotBlank String content,
            String codeSnippet,
            String codeLanguage,
            String keyTakeaway
    ) {}

    // --- Learning Screen ---
    public record LessonContentDto(
            Long id,
            Long moduleId,
            String moduleTitle,
            String title,
            String contentType,
            int durationMinutes,
            String videoUrl,
            String content,
            String codeSnippet,
            String codeLanguage,
            String keyTakeaway,
            boolean completed,
            boolean bookmarked,
            String note
    ) {}

    public record LearningWorkspaceDto(
            Long courseId,
            String courseTitle,
            String courseCategory,
            String courseThumbnail,
            String instructorName,
            int progressPercent,
            int completedLessons,
            int totalLessons,
            Long currentLessonId,
            LessonContentDto currentLesson,
            List<ModuleSummaryDto> modules,
            List<QuizSummaryDto> quizzes,
            boolean certificateEligible,
            String certificateCode
    ) {}

    public record ProgressToggleRequest(boolean completed) {}
    public record NoteUpdateRequest(@NotNull String content) {}

    public record BookmarkDto(
            Long id,
            Long lessonId,
            Long courseId,
            String courseTitle,
            String lessonTitle,
            String contentType,
            int durationMinutes,
            Instant createdAt
    ) {}

    public record DashboardDto(
            int enrolledCoursesCount,
            int completedCoursesCount,
            long completedLessonsCount,
            int quizzesPassedCount,
            int averageQuizScore,
            int certificatesCount,
            int bookmarksCount,
            List<CourseCardDto> enrolledCourses,
            List<QuizAttemptSummaryDto> recentAttempts,
            List<BookmarkDto> bookmarks,
            List<CertificateDto> certificates
    ) {}

    // --- Quizzes / Tests ---
    public record QuizOptionDto(Long id, String optionText) {}

    public record QuizQuestionDto(
            Long id,
            String prompt,
            int points,
            int orderIndex,
            List<QuizOptionDto> options
    ) {}

    public record QuizTakeDto(
            Long id,
            Long courseId,
            String courseTitle,
            String title,
            String description,
            int passingScorePercent,
            int timeLimitMinutes,
            int totalPoints,
            List<QuizQuestionDto> questions
    ) {}

    public record QuizAnswerSubmission(
            @NotNull Long questionId,
            Long selectedOptionId
    ) {}

    public record QuizSubmitRequest(
            @Min(0) int durationSeconds,
            @NotNull List<QuizAnswerSubmission> answers
    ) {}

    public record GradedQuestionDto(
            Long questionId,
            String prompt,
            String explanation,
            Long selectedOptionId,
            String selectedOptionText,
            Long correctOptionId,
            String correctOptionText,
            boolean correct,
            int pointsEarned,
            int pointsPossible
    ) {}

    public record QuizAttemptResultDto(
            Long attemptId,
            Long quizId,
            Long courseId,
            String courseTitle,
            String quizTitle,
            int scorePoints,
            int totalPoints,
            int scorePercent,
            int passingScorePercent,
            boolean passed,
            int durationSeconds,
            Instant submittedAt,
            boolean certificateIssued,
            String certificateCode,
            List<GradedQuestionDto> breakdown
    ) {}

    public record QuizAttemptSummaryDto(
            Long attemptId,
            Long quizId,
            Long courseId,
            String courseTitle,
            String quizTitle,
            int scorePoints,
            int totalPoints,
            int scorePercent,
            boolean passed,
            int durationSeconds,
            Instant submittedAt
    ) {}

    public record CreateQuizOptionInput(@NotBlank String optionText, boolean correct) {}
    public record CreateQuizQuestionInput(
            @NotBlank String prompt,
            String explanation,
            @Min(1) @Max(20) int points,
            @NotEmpty @Size(min = 2) List<CreateQuizOptionInput> options
    ) {}
    public record CreateQuizRequest(
            @NotNull Long courseId,
            @NotBlank @Size(max = 180) String title,
            String description,
            @Min(10) @Max(100) int passingScorePercent,
            @Min(1) @Max(180) int timeLimitMinutes,
            @NotEmpty List<CreateQuizQuestionInput> questions
    ) {}

    // --- Discussions ---
    public record DiscussionPostDto(
            Long id,
            Long courseId,
            String authorName,
            Role authorRole,
            String title,
            String body,
            Instant createdAt
    ) {}

    public record CreateDiscussionRequest(
            @NotBlank @Size(min = 3, max = 180) String title,
            @NotBlank @Size(min = 5, max = 3000) String body
    ) {}

    // --- Certificates ---
    public record CertificateDto(
            Long id,
            String certificateCode,
            Long courseId,
            String courseTitle,
            String courseCategory,
            String instructorName,
            String learnerName,
            int finalQuizScore,
            Instant issuedAt
    ) {}

    // --- Admin ---
    public record AdminOverviewDto(
            long totalUsers,
            long totalStudents,
            long totalInstructors,
            long totalCourses,
            long publishedCourses,
            long totalEnrollments,
            long totalQuizAttempts,
            long totalCertificates,
            List<CourseCardDto> courses
    ) {}

    public record RoleUpdateRequest(@NotNull Role role) {}
    public record PublishToggleRequest(boolean published) {}
}
