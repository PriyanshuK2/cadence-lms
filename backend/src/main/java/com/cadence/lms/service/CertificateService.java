package com.cadence.lms.service;

import com.cadence.lms.dto.LmsDtos.CertificateDto;
import com.cadence.lms.entity.*;
import com.cadence.lms.exception.ApiException;
import com.cadence.lms.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public CertificateService(CertificateRepository certificateRepository,
                              EnrollmentRepository enrollmentRepository,
                              QuizRepository quizRepository,
                              QuizAttemptRepository attemptRepository,
                              UserRepository userRepository,
                              CourseRepository courseRepository) {
        this.certificateRepository = certificateRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.quizRepository = quizRepository;
        this.attemptRepository = attemptRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<CertificateDto> listUserCertificates(Long userId) {
        return certificateRepository.findByUserIdOrderByIssuedAtDesc(userId).stream()
                .map(CertificateService::toDto)
                .toList();
    }

    @Transactional
    public CertificateDto issueCertificate(Long userId, Long courseId) {
        CertificateDto dto = issueIfEligible(userId, courseId);
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Complete 100% of lessons and pass the course assessment to claim this certificate.");
        }
        return dto;
    }

    @Transactional
    public CertificateDto issueIfEligible(Long userId, Long courseId) {
        Optional<Certificate> existing = certificateRepository.findByUserIdAndCourseId(userId, courseId);
        if (existing.isPresent()) {
            return toDto(existing.get());
        }

        Optional<Enrollment> enrollmentOpt = enrollmentRepository.findByUserIdAndCourseId(userId, courseId);
        if (enrollmentOpt.isEmpty() || enrollmentOpt.get().getProgressPercent() < 100) {
            return null;
        }

        List<Quiz> quizzes = quizRepository.findByCourseIdAndPublishedTrueOrderByIdAsc(courseId);
        int bestScore = 100;
        if (!quizzes.isEmpty()) {
            List<QuizAttempt> attempts = attemptRepository.findByUserIdAndQuizCourseIdOrderBySubmittedAtDesc(userId, courseId);
            boolean passed = attempts.stream().anyMatch(QuizAttempt::isPassed);
            if (!passed) return null;
            bestScore = attempts.stream().filter(QuizAttempt::isPassed)
                    .mapToInt(QuizAttempt::getScorePercent).max().orElse(100);
        }

        User user = userRepository.findById(userId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();
        String code = "CAD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Certificate cert = certificateRepository.save(new Certificate(code, user, course, bestScore));
        return toDto(cert);
    }

    @Transactional(readOnly = true)
    public CertificateDto verifyCode(String code) {
        Certificate cert = certificateRepository.findByCertificateCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No certificate matches that verification code."));
        return toDto(cert);
    }

    public static CertificateDto toDto(Certificate cert) {
        return new CertificateDto(
                cert.getId(),
                cert.getCertificateCode(),
                cert.getCourse().getId(),
                cert.getCourse().getTitle(),
                cert.getCourse().getCategory(),
                cert.getCourse().getInstructor().getFullName(),
                cert.getUser().getFullName(),
                cert.getFinalQuizScore(),
                cert.getIssuedAt()
        );
    }
}
