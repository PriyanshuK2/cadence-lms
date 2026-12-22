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
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository progressRepository;
    private final BookmarkRepository bookmarkRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CertificateRepository certificateRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository,
                         CourseModuleRepository moduleRepository,
                         LessonRepository lessonRepository,
                         EnrollmentRepository enrollmentRepository,
                         LessonProgressRepository progressRepository,
                         BookmarkRepository bookmarkRepository,
                         QuizRepository quizRepository,
                         QuizAttemptRepository attemptRepository,
                         CertificateRepository certificateRepository,
                         UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.quizRepository = quizRepository;
        this.attemptRepository = attemptRepository;
        this.certificateRepository = certificateRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseCardDto> listPublishedCourses(String search, String category, String level, Long currentUserId) {
        List<Course> courses = courseRepository.findByPublishedTrueOrderByCreatedAtDesc();
        return courses.stream()
                .filter(c -> category == null || category.isBlank() || category.equalsIgnoreCase("All")
                        || c.getCategory().equalsIgnoreCase(category))
                .filter(c -> level == null || level.isBlank() || level.equalsIgnoreCase("All")
                        || c.getLevel().equalsIgnoreCase(level))
                .filter(c -> {
                    if (search == null || search.isBlank()) return true;
                    String q = search.toLowerCase();
                    return c.getTitle().toLowerCase().contains(q)
                            || c.getSummary().toLowerCase().contains(q)
                            || c.getCategory().toLowerCase().contains(q)
                            || c.getInstructor().getFullName().toLowerCase().contains(q);
                })
                .map(c -> toCardDto(c, currentUserId))
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseDetailDto getCourseDetail(Long courseId, Long currentUserId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));

        Optional<Enrollment> enrollmentOpt = currentUserId == null
                ? Optional.empty()
                : enrollmentRepository.findByUserIdAndCourseId(currentUserId, courseId);

        Set<Long> completedIds = currentUserId == null ? Set.of() :
                progressRepository.findCompletedByUserAndCourse(currentUserId, courseId).stream()
                        .map(lp -> lp.getLesson().getId())
                        .collect(Collectors.toSet());

        Set<Long> bookmarkedIds = currentUserId == null ? Set.of() :
                bookmarkRepository.findByUserIdOrderByCreatedAtDesc(currentUserId).stream()
                        .map(b -> b.getLesson().getId())
                        .collect(Collectors.toSet());

        List<CourseModule> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        List<ModuleSummaryDto> moduleDtos = new ArrayList<>();
        int totalLessons = 0;
        Long firstLessonId = null;

        for (CourseModule mod : modules) {
            List<Lesson> lessons = lessonRepository.findByModuleIdOrderByOrderIndexAsc(mod.getId());
            List<LessonSummaryDto> lessonDtos = new ArrayList<>();
            for (Lesson l : lessons) {
                if (firstLessonId == null) firstLessonId = l.getId();
                totalLessons++;
                lessonDtos.add(new LessonSummaryDto(
                        l.getId(), l.getTitle(), l.getContentType(),
                        l.getDurationMinutes(), l.getOrderIndex(),
                        completedIds.contains(l.getId()),
                        bookmarkedIds.contains(l.getId())
                ));
            }
            moduleDtos.add(new ModuleSummaryDto(mod.getId(), mod.getTitle(), mod.getDescription(), mod.getOrderIndex(), lessonDtos));
        }

        List<QuizSummaryDto> quizDtos = buildQuizSummaries(course, currentUserId);
        boolean passedAnyQuiz = quizDtos.stream().anyMatch(QuizSummaryDto::passed);
        int progress = enrollmentOpt.map(Enrollment::getProgressPercent).orElse(0);

        String certCode = null;
        if (currentUserId != null) {
            certCode = certificateRepository.findByUserIdAndCourseId(currentUserId, courseId)
                    .map(Certificate::getCertificateCode).orElse(null);
        }

        List<String> outcomes = (course.getLearningOutcomes() == null || course.getLearningOutcomes().isBlank())
                ? List.of()
                : Arrays.stream(course.getLearningOutcomes().split("\\|"))
                        .map(String::trim).filter(s -> !s.isEmpty()).toList();

        Long resumeId = enrollmentOpt.map(Enrollment::getLastLessonId).orElse(firstLessonId);
        if (resumeId == null) resumeId = firstLessonId;

        return new CourseDetailDto(
                course.getId(), course.getTitle(), course.getSlug(),
                course.getSummary(), course.getDescription(), course.getCategory(),
                course.getLevel(), course.getThumbnailUrl(), course.getEstimatedHours(),
                course.getRating(), outcomes,
                course.getInstructor().getFullName(),
                course.getInstructor().getHeadline(),
                course.getInstructor().getBio(),
                enrollmentRepository.countByCourseId(courseId),
                course.isPublished(),
                enrollmentOpt.isPresent(),
                progress,
                resumeId,
                completedIds.size(),
                totalLessons,
                moduleDtos,
                quizDtos,
                enrollmentOpt.isPresent() && progress >= 100 && (quizDtos.isEmpty() || passedAnyQuiz),
                certCode
        );
    }

    @Transactional
    public Enrollment enroll(Long userId, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        Optional<Enrollment> existing = enrollmentRepository.findByUserIdAndCourseId(userId, courseId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Enrollment enrollment = new Enrollment(user, course);
        List<Lesson> lessons = lessonRepository.findByCourseIdOrdered(courseId);
        if (!lessons.isEmpty()) {
            enrollment.setLastLessonId(lessons.get(0).getId());
        }
        return enrollmentRepository.save(enrollment);
    }

    @Transactional(readOnly = true)
    public List<CourseCardDto> listInstructorCourses(Long userId, Role role) {
        List<Course> courses = role == Role.ADMIN
                ? courseRepository.findAllByOrderByCreatedAtDesc()
                : courseRepository.findByInstructorIdOrderByCreatedAtDesc(userId);
        return courses.stream().map(c -> toCardDto(c, userId)).toList();
    }

    @Transactional
    public CourseCardDto createCourse(Long instructorId, CreateCourseRequest request) {
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Instructor not found."));
        String baseSlug = request.title().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        String slug = baseSlug;
        int i = 1;
        while (courseRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + (++i);
        }

        Course course = new Course();
        course.setTitle(request.title().trim());
        course.setSlug(slug);
        course.setSummary(request.summary().trim());
        course.setDescription(request.description().trim());
        course.setCategory(request.category().trim());
        course.setLevel(request.level().trim());
        course.setEstimatedHours(request.estimatedHours());
        course.setThumbnailUrl((request.thumbnailUrl() == null || request.thumbnailUrl().isBlank())
                ? "/images/course-system-design.jpg"
                : request.thumbnailUrl().trim());
        course.setLearningOutcomes(request.learningOutcomes() == null ? "" : request.learningOutcomes().trim());
        course.setPublished(request.published());
        course.setRating(4.8);
        course.setInstructor(instructor);
        course = courseRepository.save(course);
        return toCardDto(course, instructorId);
    }

    @Transactional
    public ModuleSummaryDto addModule(Long courseId, Long actorId, Role actorRole, CreateModuleRequest request) {
        Course course = getEditableCourse(courseId, actorId, actorRole);
        int nextOrder = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId).size() + 1;
        CourseModule mod = moduleRepository.save(new CourseModule(request.title().trim(),
                request.description() == null ? "" : request.description().trim(), nextOrder, course));
        return new ModuleSummaryDto(mod.getId(), mod.getTitle(), mod.getDescription(), mod.getOrderIndex(), List.of());
    }

    @Transactional
    public LessonSummaryDto addLesson(Long moduleId, Long actorId, Role actorRole, CreateLessonRequest request) {
        CourseModule mod = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Module not found."));
        getEditableCourse(mod.getCourse().getId(), actorId, actorRole);
        int nextOrder = lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId).size() + 1;

        Lesson lesson = new Lesson();
        lesson.setModule(mod);
        lesson.setTitle(request.title().trim());
        lesson.setContentType(request.contentType().trim().toUpperCase());
        lesson.setDurationMinutes(request.durationMinutes());
        lesson.setOrderIndex(nextOrder);
        lesson.setVideoUrl(request.videoUrl());
        lesson.setContent(request.content());
        lesson.setCodeSnippet(request.codeSnippet());
        lesson.setCodeLanguage(request.codeLanguage());
        lesson.setKeyTakeaway(request.keyTakeaway());
        lesson = lessonRepository.save(lesson);
        return new LessonSummaryDto(lesson.getId(), lesson.getTitle(), lesson.getContentType(),
                lesson.getDurationMinutes(), lesson.getOrderIndex(), false, false);
    }

    @Transactional
    public CourseCardDto togglePublish(Long courseId, Long actorId, Role actorRole, boolean published) {
        Course course = getEditableCourse(courseId, actorId, actorRole);
        course.setPublished(published);
        return toCardDto(courseRepository.save(course), actorId);
    }

    public Course getEditableCourse(Long courseId, Long actorId, Role actorRole) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found."));
        if (actorRole != Role.ADMIN && !course.getInstructor().getId().equals(actorId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only edit courses you own.");
        }
        return course;
    }

    public CourseCardDto toCardDto(Course c, Long currentUserId) {
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(c.getId());
        int lessonCount = (int) lessonRepository.countByCourseId(c.getId());
        int quizCount = quizRepository.findByCourseIdAndPublishedTrueOrderByIdAsc(c.getId()).size();
        Optional<Enrollment> enrollmentOpt = currentUserId == null
                ? Optional.empty()
                : enrollmentRepository.findByUserIdAndCourseId(currentUserId, c.getId());
        return new CourseCardDto(
                c.getId(), c.getTitle(), c.getSlug(), c.getSummary(),
                c.getCategory(), c.getLevel(), c.getThumbnailUrl(),
                c.getEstimatedHours(), c.getRating(),
                c.getInstructor().getFullName(),
                modules.size(), lessonCount, quizCount,
                enrollmentRepository.countByCourseId(c.getId()),
                c.isPublished(),
                enrollmentOpt.isPresent(),
                enrollmentOpt.map(Enrollment::getProgressPercent).orElse(0)
        );
    }

    public List<QuizSummaryDto> buildQuizSummaries(Course course, Long userId) {
        return quizRepository.findByCourseIdAndPublishedTrueOrderByIdAsc(course.getId()).stream()
                .map(q -> toQuizSummary(q, userId))
                .toList();
    }

    public QuizSummaryDto toQuizSummary(Quiz q, Long userId) {
        List<QuizAttempt> attempts = userId == null ? List.of()
                : attemptRepository.findByUserIdAndQuizIdOrderBySubmittedAtDesc(userId, q.getId());
        Integer best = attempts.stream().mapToInt(QuizAttempt::getScorePercent).max().stream().boxed().findFirst().orElse(null);
        boolean passed = attempts.stream().anyMatch(QuizAttempt::isPassed);
        return new QuizSummaryDto(
                q.getId(),
                q.getCourse().getId(),
                q.getCourse().getTitle(),
                q.getCourse().getCategory(),
                q.getTitle(),
                q.getDescription(),
                q.getPassingScorePercent(),
                q.getTimeLimitMinutes(),
                q.getQuestions().size(),
                best,
                passed,
                attempts.size()
        );
    }

    @Transactional
    public void recalculateEnrollmentProgress(User user, Course course, Long latestLessonId) {
        Enrollment enrollment = enrollmentRepository.findByUserIdAndCourseId(user.getId(), course.getId())
                .orElseGet(() -> enrollmentRepository.save(new Enrollment(user, course)));
        long total = lessonRepository.countByCourseId(course.getId());
        long completed = progressRepository.findCompletedByUserAndCourse(user.getId(), course.getId()).size();
        int pct = total == 0 ? 0 : (int) Math.round((completed * 100.0) / total);
        enrollment.setProgressPercent(Math.min(100, pct));
        if (latestLessonId != null) enrollment.setLastLessonId(latestLessonId);
        enrollment.setLastAccessedAt(Instant.now());
        if (pct >= 100 && enrollment.getCompletedAt() == null) {
            enrollment.setCompletedAt(Instant.now());
        }
        enrollmentRepository.save(enrollment);
    }
}
