package com.cadence.lms.service;

import com.cadence.lms.dto.LmsDtos.AdminOverviewDto;
import com.cadence.lms.dto.LmsDtos.CourseCardDto;
import com.cadence.lms.dto.LmsDtos.UserDto;
import com.cadence.lms.entity.Course;
import com.cadence.lms.entity.Role;
import com.cadence.lms.entity.User;
import com.cadence.lms.exception.ApiException;
import com.cadence.lms.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final QuizAttemptRepository attemptRepository;
    private final CertificateRepository certificateRepository;
    private final CourseService courseService;

    public AdminService(UserRepository userRepository,
                        CourseRepository courseRepository,
                        EnrollmentRepository enrollmentRepository,
                        QuizAttemptRepository attemptRepository,
                        CertificateRepository certificateRepository,
                        CourseService courseService) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attemptRepository = attemptRepository;
        this.certificateRepository = certificateRepository;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public AdminOverviewDto getOverview(Long adminId) {
        List<User> users = userRepository.findAll();
        long students = users.stream().filter(u -> u.getRole() == Role.STUDENT).count();
        long instructors = users.stream().filter(u -> u.getRole() == Role.INSTRUCTOR).count();
        List<Course> courses = courseRepository.findAllByOrderByCreatedAtDesc();
        long published = courses.stream().filter(Course::isPublished).count();
        List<CourseCardDto> courseDtos = courses.stream().map(c -> courseService.toCardDto(c, adminId)).toList();

        return new AdminOverviewDto(
                users.size(), students, instructors,
                courses.size(), published,
                enrollmentRepository.count(),
                attemptRepository.count(),
                certificateRepository.count(),
                courseDtos
        );
    }

    @Transactional(readOnly = true)
    public List<UserDto> listUsers() {
        return userRepository.findAll().stream().map(AuthService::toDto).toList();
    }

    @Transactional
    public UserDto updateUserRole(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found."));
        user.setRole(role);
        return AuthService.toDto(userRepository.save(user));
    }
}
