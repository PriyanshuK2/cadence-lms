package com.cadence.lms.service;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.entity.*;
import com.cadence.lms.exception.ApiException;
import com.cadence.lms.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LearningService {

    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository progressRepository;
    private final BookmarkRepository bookmarkRepository;
    private final LessonNoteRepository noteRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    public LearningService(CourseRepository courseRepository,
                           CourseModuleRepository moduleRepository,
                           LessonRepository lessonRepository,
                           EnrollmentRepository enrollmentRepository,
                           LessonProgressRepository progressRepository,
                           BookmarkRepository bookmarkRepository,
                           LessonNoteRepository noteRepository,
                           QuizAttemptRepository attemptRepository,
                           CertificateRepository certificateRepository,
                           UserRepository userRepository,
                           CourseService courseService) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.noteRepository = noteRepository;
        this.attemptRepository = attemptRepository;
        this.certificateRepository = certificateRepository;
        this.userRepository = userRepository;
        this.courseService = courseService;
    }

    @Transactional
    public LearningWorkspaceDto getWorkspace(Long userId, Long courseId, Long requestedLessonId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        // Auto-enroll on workspace open for seamless learning experience
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseGet(() -> courseService.enroll(userId, courseId));

        List<Lesson> orderedLessons = lessonRepository.findByCourseIdOrdered(courseId);
        if (orderedLessons.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "This course has no lessons yet.");
        }

        Long targetLessonId = requestedLessonId != null ? requestedLessonId
                : (enrollment.getLastLessonId() != null ? enrollment.getLastLessonId() : orderedLessons.get(0).getId());

        Lesson currentLesson = orderedLessons.stream()
                .filter(l -> l.getId().equals(targetLessonId))
                .findFirst()
                .orElse(orderedLessons.get(0));

        enrollment.setLastLessonId(currentLesson.getId());
        enrollment.setLastAccessedAt(Instant.now());
        enrollmentRepository.save(enrollment);

        Set<Long> completedIds = progressRepository.findCompletedByUserAndCourse(userId, courseId).stream()
                .map(lp -> lp.getLesson().getId())
                .collect(Collectors.toSet());

        Set<Long> bookmarkedIds = bookmarkRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(b -> b.getLesson().getId())
                .collect(Collectors.toSet());

        List<CourseModule> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        List<ModuleSummaryDto> moduleDtos = new ArrayList<>();
        for (CourseModule mod : modules) {
            List<LessonSummaryDto> lessonDtos = lessonRepository.findByModuleIdOrderByOrderIndexAsc(mod.getId()).stream()
                    .map(l -> new LessonSummaryDto(
                            l.getId(), l.getTitle(), l.getContentType(),
                            l.getDurationMinutes(), l.getOrderIndex(),
                            completedIds.contains(l.getId()),
                            bookmarkedIds.contains(l.getId())
                    )).toList();
            moduleDtos.add(new ModuleSummaryDto(mod.getId(), mod.getTitle(), mod.getDescription(), mod.getOrderIndex(), lessonDtos));
        }

        String noteText = noteRepository.findByUserIdAndLessonId(userId, currentLesson.getId())
                .map(LessonNote::getContent).orElse("");

        LessonContentDto currentDto = new LessonContentDto(
                currentLesson.getId(),
                currentLesson.getModule().getId(),
                currentLesson.getModule().getTitle(),
                currentLesson.getTitle(),
                currentLesson.getContentType(),
                currentLesson.getDurationMinutes(),
                currentLesson.getVideoUrl(),
                currentLesson.getContent(),
                currentLesson.getCodeSnippet(),
                currentLesson.getCodeLanguage(),
                currentLesson.getKeyTakeaway(),
                completedIds.contains(currentLesson.getId()),
                bookmarkedIds.contains(currentLesson.getId()),
                noteText
        );

        List<QuizSummaryDto> quizzes = courseService.buildQuizSummaries(course, userId);
        boolean passedAnyQuiz = quizzes.stream().anyMatch(QuizSummaryDto::passed);
        String certCode = certificateRepository.findByUserIdAndCourseId(userId, courseId)
                .map(Certificate::getCertificateCode).orElse(null);

        return new LearningWorkspaceDto(
                course.getId(), course.getTitle(), course.getCategory(), course.getThumbnailUrl(),
                course.getInstructor().getFullName(),
                enrollment.getProgressPercent(),
                completedIds.size(), orderedLessons.size(),
                currentLesson.getId(), currentDto,
                moduleDtos, quizzes,
                enrollment.getProgressPercent() >= 100 && (quizzes.isEmpty() || passedAnyQuiz),
                certCode
        );
    }

    @Transactional
    public Map<String, Object> toggleLessonProgress(Long userId, Long lessonId, boolean completed) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Lesson not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        LessonProgress progress = progressRepository.findByUserIdAndLessonId(userId, lessonId)
                .orElseGet(() -> new LessonProgress(user, lesson, completed));
        progress.setCompleted(completed);
        progressRepository.save(progress);

        Course course = lesson.getModule().getCourse();
        courseService.recalculateEnrollmentProgress(user, course, lessonId);
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(userId, course.getId()).orElseThrow();

        return Map.of(
                "lessonId", lessonId,
                "completed", completed,
                "courseProgressPercent", enrollment.getProgressPercent(),
                "courseCompleted", enrollment.getProgressPercent() >= 100
        );
    }

    @Transactional
    public Map<String, Object> saveNote(Long userId, Long lessonId, String content) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Lesson not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        LessonNote note = noteRepository.findByUserIdAndLessonId(userId, lessonId)
                .orElseGet(() -> new LessonNote(user, lesson, content));
        note.setContent(content);
        note = noteRepository.save(note);
        return Map.of("lessonId", lessonId, "content", note.getContent(), "updatedAt", note.getUpdatedAt().toString());
    }

    @Transactional
    public Map<String, Object> toggleBookmark(Long userId, Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Lesson not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        Optional<Bookmark> existing = bookmarkRepository.findByUserIdAndLessonId(userId, lessonId);
        boolean bookmarked;
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            bookmarked = false;
        } else {
            bookmarkRepository.save(new Bookmark(user, lesson));
            bookmarked = true;
        }
        return Map.of("lessonId", lessonId, "bookmarked", bookmarked);
    }

    @Transactional(readOnly = true)
    public List<BookmarkDto> listBookmarks(Long userId) {
        return bookmarkRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(b -> new BookmarkDto(
                        b.getId(),
                        b.getLesson().getId(),
                        b.getLesson().getModule().getCourse().getId(),
                        b.getLesson().getModule().getCourse().getTitle(),
                        b.getLesson().getTitle(),
                        b.getLesson().getContentType(),
                        b.getLesson().getDurationMinutes(),
                        b.getCreatedAt()
                )).toList();
    }

    @Transactional(readOnly = true)
    public DashboardDto getDashboard(Long userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByUserIdOrderByLastAccessedAtDesc(userId);
        List<CourseCardDto> enrolledCards = enrollments.stream()
                .map(e -> courseService.toCardDto(e.getCourse(), userId))
                .toList();
        int completedCourses = (int) enrollments.stream().filter(e -> e.getProgressPercent() >= 100).count();
        long completedLessons = progressRepository.countCompletedByUser(userId);

        List<QuizAttempt> attempts = attemptRepository.findByUserIdOrderBySubmittedAtDesc(userId);
        int quizzesPassed = (int) attempts.stream().filter(QuizAttempt::isPassed).map(a -> a.getQuiz().getId()).distinct().count();
        int avgScore = attempts.isEmpty() ? 0 : (int) Math.round(attempts.stream().mapToInt(QuizAttempt::getScorePercent).average().orElse(0));

        List<QuizAttemptSummaryDto> recentAttempts = attempts.stream().limit(8)
                .map(a -> new QuizAttemptSummaryDto(
                        a.getId(), a.getQuiz().getId(), a.getQuiz().getCourse().getId(),
                        a.getQuiz().getCourse().getTitle(), a.getQuiz().getTitle(),
                        a.getScorePoints(), a.getTotalPoints(), a.getScorePercent(),
                        a.isPassed(), a.getDurationSeconds(), a.getSubmittedAt()
                )).toList();

        List<BookmarkDto> bookmarks = listBookmarks(userId);
        List<CertificateDto> certs = certificateRepository.findByUserIdOrderByIssuedAtDesc(userId).stream()
                .map(CertificateService::toDto).toList();

        return new DashboardDto(
                enrollments.size(), completedCourses, completedLessons,
                quizzesPassed, avgScore, certs.size(), bookmarks.size(),
                enrolledCards, recentAttempts, bookmarks, certs
        );
    }
}
