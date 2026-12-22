package com.cadence.lms.service;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.entity.*;
import com.cadence.lms.exception.ApiException;
import com.cadence.lms.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateService certificateService;
    private final CourseService courseService;

    public QuizService(QuizRepository quizRepository,
                       QuizAttemptRepository attemptRepository,
                       UserRepository userRepository,
                       EnrollmentRepository enrollmentRepository,
                       CertificateService certificateService,
                       CourseService courseService) {
        this.quizRepository = quizRepository;
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.certificateService = certificateService;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public List<QuizSummaryDto> listAllQuizzes(Long userId) {
        return quizRepository.findByPublishedTrueOrderByIdAsc().stream()
                .map(q -> courseService.toQuizSummary(q, userId))
                .toList();
    }

    /**
     * Never exposes correct answers or explanations before submission.
     */
    @Transactional(readOnly = true)
    public QuizTakeDto getQuizForTaking(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Quiz not found."));

        int totalPoints = quiz.getQuestions().stream().mapToInt(QuizQuestion::getPoints).sum();
        List<QuizQuestionDto> questionDtos = quiz.getQuestions().stream()
                .map(q -> new QuizQuestionDto(
                        q.getId(),
                        q.getPrompt(),
                        q.getPoints(),
                        q.getOrderIndex(),
                        q.getOptions().stream()
                                .map(opt -> new QuizOptionDto(opt.getId(), opt.getOptionText()))
                                .toList()
                )).toList();

        return new QuizTakeDto(
                quiz.getId(),
                quiz.getCourse().getId(),
                quiz.getCourse().getTitle(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getPassingScorePercent(),
                quiz.getTimeLimitMinutes(),
                totalPoints,
                questionDtos
        );
    }

    @Transactional
    public QuizAttemptResultDto submitQuiz(Long userId, Long quizId, QuizSubmitRequest request) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Quiz not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));

        Map<Long, Long> submittedByQuestion = request.answers().stream()
                .filter(a -> a.selectedOptionId() != null)
                .collect(Collectors.toMap(
                        QuizAnswerSubmission::questionId,
                        QuizAnswerSubmission::selectedOptionId,
                        (first, second) -> second
                ));

        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setQuiz(quiz);
        attempt.setDurationSeconds(Math.max(0, request.durationSeconds()));

        int scorePoints = 0;
        int totalPoints = 0;
        List<GradedQuestionDto> breakdown = new ArrayList<>();

        for (QuizQuestion question : quiz.getQuestions()) {
            totalPoints += question.getPoints();
            Long selectedId = submittedByQuestion.get(question.getId());
            QuizOption selectedOpt = question.getOptions().stream()
                    .filter(o -> o.getId().equals(selectedId))
                    .findFirst().orElse(null);
            QuizOption correctOpt = question.getOptions().stream()
                    .filter(QuizOption::isCorrect)
                    .findFirst().orElse(null);

            boolean isCorrect = selectedOpt != null && selectedOpt.isCorrect();
            int earned = isCorrect ? question.getPoints() : 0;
            scorePoints += earned;

            attempt.getAnswers().add(new QuizAnswer(attempt, question, selectedOpt, isCorrect));
            breakdown.add(new GradedQuestionDto(
                    question.getId(),
                    question.getPrompt(),
                    question.getExplanation(),
                    selectedOpt != null ? selectedOpt.getId() : null,
                    selectedOpt != null ? selectedOpt.getOptionText() : "Unanswered",
                    correctOpt != null ? correctOpt.getId() : null,
                    correctOpt != null ? correctOpt.getOptionText() : "",
                    isCorrect,
                    earned,
                    question.getPoints()
            ));
        }

        int scorePercent = totalPoints == 0 ? 0 : (int) Math.round((scorePoints * 100.0) / totalPoints);
        boolean passed = scorePercent >= quiz.getPassingScorePercent();

        attempt.setScorePoints(scorePoints);
        attempt.setTotalPoints(totalPoints);
        attempt.setScorePercent(scorePercent);
        attempt.setPassed(passed);
        attempt = attemptRepository.save(attempt);

        // Automatically issue a certificate if course lessons are 100% done and user passed
        String certCode = null;
        boolean certIssued = false;
        if (passed) {
            boolean courseDone = enrollmentRepository.findByUserIdAndCourseId(userId, quiz.getCourse().getId())
                    .map(e -> e.getProgressPercent() >= 100)
                    .orElse(false);
            if (courseDone) {
                CertificateDto cert = certificateService.issueIfEligible(userId, quiz.getCourse().getId());
                if (cert != null) {
                    certCode = cert.certificateCode();
                    certIssued = true;
                }
            }
        }

        return new QuizAttemptResultDto(
                attempt.getId(), quiz.getId(), quiz.getCourse().getId(),
                quiz.getCourse().getTitle(), quiz.getTitle(),
                scorePoints, totalPoints, scorePercent,
                quiz.getPassingScorePercent(), passed,
                attempt.getDurationSeconds(), attempt.getSubmittedAt(),
                certIssued, certCode, breakdown
        );
    }

    @Transactional(readOnly = true)
    public List<QuizAttemptSummaryDto> listUserAttempts(Long userId) {
        return attemptRepository.findByUserIdOrderBySubmittedAtDesc(userId).stream()
                .map(a -> new QuizAttemptSummaryDto(
                        a.getId(), a.getQuiz().getId(), a.getQuiz().getCourse().getId(),
                        a.getQuiz().getCourse().getTitle(), a.getQuiz().getTitle(),
                        a.getScorePoints(), a.getTotalPoints(), a.getScorePercent(),
                        a.isPassed(), a.getDurationSeconds(), a.getSubmittedAt()
                )).toList();
    }

    @Transactional
    public QuizSummaryDto createQuiz(Long actorId, Role actorRole, CreateQuizRequest request) {
        Course course = courseService.getEditableCourse(request.courseId(), actorId, actorRole);
        Quiz quiz = new Quiz();
        quiz.setCourse(course);
        quiz.setTitle(request.title().trim());
        quiz.setDescription(request.description() == null ? "" : request.description().trim());
        quiz.setPassingScorePercent(request.passingScorePercent());
        quiz.setTimeLimitMinutes(request.timeLimitMinutes());
        quiz.setPublished(true);

        int idx = 1;
        for (CreateQuizQuestionInput qInput : request.questions()) {
            boolean hasCorrect = qInput.options().stream().anyMatch(CreateQuizOptionInput::correct);
            if (!hasCorrect) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Each question must mark at least one correct option.");
            }
            QuizQuestion qq = new QuizQuestion();
            qq.setQuiz(quiz);
            qq.setPrompt(qInput.prompt().trim());
            qq.setExplanation(qInput.explanation() == null ? "" : qInput.explanation().trim());
            qq.setPoints(qInput.points());
            qq.setOrderIndex(idx++);
            for (CreateQuizOptionInput optInput : qInput.options()) {
                qq.getOptions().add(new QuizOption(optInput.optionText().trim(), optInput.correct(), qq));
            }
            quiz.getQuestions().add(qq);
        }

        quiz = quizRepository.save(quiz);
        return courseService.toQuizSummary(quiz, actorId);
    }
}
