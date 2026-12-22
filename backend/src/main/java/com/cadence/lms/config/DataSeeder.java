package com.cadence.lms.config;

import com.cadence.lms.entity.*;
import com.cadence.lms.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository progressRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final BookmarkRepository bookmarkRepository;
    private final LessonNoteRepository noteRepository;
    private final DiscussionPostRepository discussionRepository;
    private final CertificateRepository certificateRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      CourseRepository courseRepository,
                      CourseModuleRepository moduleRepository,
                      LessonRepository lessonRepository,
                      EnrollmentRepository enrollmentRepository,
                      LessonProgressRepository progressRepository,
                      QuizRepository quizRepository,
                      QuizAttemptRepository attemptRepository,
                      BookmarkRepository bookmarkRepository,
                      LessonNoteRepository noteRepository,
                      DiscussionPostRepository discussionRepository,
                      CertificateRepository certificateRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
        this.quizRepository = quizRepository;
        this.attemptRepository = attemptRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.noteRepository = noteRepository;
        this.discussionRepository = discussionRepository;
        this.certificateRepository = certificateRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // --- Demo Users ---
        User student = userRepository.save(new User(
                "Aarav Mehta",
                "student@cadence.lms",
                passwordEncoder.encode("Student123!"),
                Role.STUDENT,
                "Full-Stack Engineering Fellow",
                "Building resilient web services with Java, Spring Boot, MySQL, and React."
        ));

        User instructor = userRepository.save(new User(
                "Dr. Elena Rostova",
                "instructor@cadence.lms",
                passwordEncoder.encode("Instructor123!"),
                Role.INSTRUCTOR,
                "Principal Backend Architect",
                "12 years designing distributed JVM platforms, relational schemas, and accessible developer tools."
        ));

        User instructor2 = userRepository.save(new User(
                "Marcus Vance",
                "marcus@cadence.lms",
                passwordEncoder.encode("Instructor123!"),
                Role.INSTRUCTOR,
                "Staff Design Engineer",
                "Focused on editorial design systems, React architecture, and high-craft interactive interfaces."
        ));

        userRepository.save(new User(
                "Priya Nair",
                "admin@cadence.lms",
                passwordEncoder.encode("Admin123!"),
                Role.ADMIN,
                "Platform Administrator",
                "Overseeing curriculum quality, faculty roles, and learner outcomes across Cadence LMS."
        ));

        // --- Course 1: Spring Boot 3 APIs ---
        Course c1 = createCourse(
                "Spring Boot 3 Production APIs",
                "spring-boot-production-apis",
                "Architect clean, maintainable REST services with layered domain logic, validation, and JPA persistence.",
                "Go beyond toy tutorials and learn how real engineering teams structure Spring Boot 3 services. You will design explicit DTO boundaries, write resilient transactional services, craft structured error responses, and tune HikariCP pools for MySQL workloads.",
                "Backend",
                "Intermediate",
                "/images/course-spring-boot.jpg",
                14, 4.9,
                "Structure maintainable controller-service-repository layers|Enforce strict DTO contracts with Jakarta Validation|Handle errors consistently with RestControllerAdvice|Design clean transactional boundaries in Spring Data JPA",
                instructor
        );

        CourseModule c1m1 = addMod(c1, "Foundations & Architecture", "Layered boundaries, dependency injection, and configuration hygiene.", 1);
        Lesson c1l1 = addLesson(c1m1, "Designing Layered REST Boundaries", "ARTICLE", 16, 1, null,
                "A durable Spring Boot service treats HTTP controllers as thin translation layers. Controllers validate payloads, read the authenticated principal, invoke a service method, and return typed DTO records.\n\nNever serialize JPA entities directly to JSON. Entities reflect database constraints and lazy relationships; exposing them leaks internal schema details and creates unexpected N+1 queries during serialization.",
                "public record CreateCourseRequest(\n    @NotBlank @Size(min = 3, max = 180) String title,\n    @NotBlank String category,\n    @Min(1) int estimatedHours\n) {}\n\n@PostMapping(\"/courses\")\npublic ResponseEntity<CourseDto> create(@Valid @RequestBody CreateCourseRequest req) {\n    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));\n}",
                "java",
                "Keep controllers thin and separate JPA entities from public API contracts using Java records."
        );
        Lesson c1l2 = addLesson(c1m1, "Consistent Global Error Handling", "VIDEO", 18, 2,
                "https://www.youtube.com/embed/dQw4w9WgXcQ",
                "Clients rely on predictable failure shapes. By combining a custom domain exception with `@RestControllerAdvice`, every 400, 401, 403, and 404 response carries the same structured fields: timestamp, HTTP status, error reason, and human-readable message.\n\nValidation errors should map each offending field cleanly so React forms can render inline feedback immediately.",
                "@ExceptionHandler(ApiException.class)\npublic ResponseEntity<Map<String, Object>> handleApi(ApiException ex) {\n    return ResponseEntity.status(ex.getStatus()).body(Map.of(\n        \"timestamp\", Instant.now().toString(),\n        \"status\", ex.getStatus().value(),\n        \"message\", ex.getMessage()\n    ));\n}",
                "java",
                "A single @RestControllerAdvice class eliminates duplicated try/catch blocks across controllers."
        );

        CourseModule c1m2 = addMod(c1, "Persistence & Transactions", "Safe transactions, query optimization, and repository craft.", 2);
        Lesson c1l3 = addLesson(c1m2, "Mastering @Transactional & Open-In-View", "LAB", 22, 1, null,
                "Disabling `spring.jpa.open-in-view` prevents accidental database queries during JSON rendering and forces you to load every association deliberately inside the service layer.\n\nUse `@Transactional(readOnly = true)` on query methods to skip Hibernate dirty checking and let MySQL optimize read connections.",
                "spring:\n  jpa:\n    open-in-view: false\n    properties:\n      hibernate:\n        dialect: org.hibernate.dialect.MySQLDialect",
                "yaml",
                "Turn off open-in-view and mark read paths readOnly = true for predictable database latency."
        );
        addLesson(c1m2, "Writing Clean JPQL & Derived Queries", "ARTICLE", 15, 2, null,
                "Spring Data JPA derives straightforward queries directly from method names like `findByUserIdAndCourseId`. When queries span multiple associations—such as ordering lessons across modules inside a course—an explicit `@Query` keeps intent crystal clear and avoids excessive joins.",
                "@Query(\"SELECT l FROM Lesson l \" +\n       \"WHERE l.module.course.id = :courseId \" +\n       \"ORDER BY l.module.orderIndex ASC, l.orderIndex ASC\")\nList<Lesson> findByCourseIdOrdered(@Param(\"courseId\") Long courseId);",
                "java",
                "Combine derived queries for simple lookups with explicit JPQL for multi-table ordering."
        );

        Quiz q1 = addQuiz(c1, "Spring Boot Architecture Assessment",
                "Validate your understanding of layered REST design, validation, error handling, and JPA transactions.", 70, 10);
        addQuestion(q1, "Why should REST controllers return DTO records instead of raw JPA entities?",
                "Returning DTOs prevents schema coupling, hides internal fields like passwordHash, and avoids lazy-loading serialization failures.", 2, 1,
                List.of("DTOs automatically generate SQL indexes", "To decouple API contracts from database entities and prevent leaking internal fields", "JPA entities cannot be compiled in Java 21", "Spring Boot refuses to serialize @Entity classes"), 1);
        addQuestion(q1, "What is the primary benefit of setting spring.jpa.open-in-view to false?",
                "It closes the Hibernate session when the service transaction ends, catching accidental N+1 queries during view/JSON rendering.", 2, 2,
                List.of("It disables MySQL connection pooling", "It keeps database connections open until the browser disconnects", "It prevents unintended lazy SQL queries outside transactional service boundaries", "It skips entity validation on POST requests"), 2);
        addQuestion(q1, "Which annotation centralizes JSON exception mapping across all @RestController classes?",
                "@RestControllerAdvice applies @ExceptionHandler methods globally and serializes responses as JSON.", 1, 3,
                List.of("@Transactional", "@RestControllerAdvice", "@EnableMethodSecurity", "@EntityScan"), 1);

        // --- Course 2: Spring Security & JWT Mastery ---
        Course c2 = createCourse(
                "Spring Security 6 & JWT Mastery",
                "spring-security-jwt-mastery",
                "Implement stateless authentication, BCrypt password hashing, custom JWT filters, and fine-grained RBAC.",
                "Security is non-negotiable for modern platforms. This course walks step-by-step through Spring Security 6 filter chains, HMAC-SHA256 JSON Web Tokens with jjwt, custom UserDetails adapters, role-based authorization with @PreAuthorize, and hardened CORS policies.",
                "Security",
                "Advanced",
                "/images/course-security-jwt.jpg",
                12, 4.9,
                "Configure stateless SecurityFilterChain beans in Spring Security 6|Sign and verify JWTs with jjwt 0.12.6|Protect endpoints using ROLE_* authorities and @PreAuthorize|Return clean JSON 401 and 403 responses for SPAs",
                instructor
        );

        CourseModule c2m1 = addMod(c2, "Stateless Authentication", "Filter chains, BCrypt hashing, and JWT signing.", 1);
        addLesson(c2m1, "How Stateless JWT Filter Chains Work", "ARTICLE", 20, 1, null,
                "Unlike server-side HTTP sessions, a stateless JWT API stores zero session state in memory. Every protected request includes `Authorization: Bearer <token>`. Your custom `OncePerRequestFilter` validates the signature and expiration, loads the user's authorities, and populates `SecurityContextHolder` for the duration of that single request.\n\nSetting `SessionCreationPolicy.STATELESS` ensures horizontal scalability across containers without sticky sessions.",
                "http\n  .csrf(AbstractHttpConfigurer::disable)\n  .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))\n  .authorizeHttpRequests(auth -> auth\n      .requestMatchers(\"/api/auth/login\", \"/api/auth/register\").permitAll()\n      .requestMatchers(\"/api/admin/**\").hasRole(\"ADMIN\")\n      .anyRequest().authenticated())\n  .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);",
                "java",
                "Place your JWT filter before UsernamePasswordAuthenticationFilter in a stateless SecurityFilterChain."
        );
        addLesson(c2m1, "Role-Based Access Control with @PreAuthorize", "LAB", 18, 2, null,
                "Defense in depth pairs URL matchers in `SecurityConfig` with method-level authorization via `@EnableMethodSecurity`. Always check ownership in the service layer as well so an instructor cannot modify another instructor's course even if both hold `ROLE_INSTRUCTOR`.",
                "@PreAuthorize(\"hasAnyRole('INSTRUCTOR', 'ADMIN')\")\n@PostMapping(\"/api/instructor/courses\")\npublic ResponseEntity<CourseCardDto> create(@Valid @RequestBody CreateCourseRequest req) {\n    return ResponseEntity.status(HttpStatus.CREATED).body(service.createCourse(req));\n}",
                "java",
                "Combine URL rules, @PreAuthorize annotations, and resource-ownership checks in your services."
        );
        CourseModule c2m2 = addMod(c2, "Hardening & Error Responses", "Custom entry points and safe secret management.", 2);
        addLesson(c2m2, "Custom JSON 401 & 403 Handlers", "ARTICLE", 14, 1, null,
                "Single-page applications like React expect JSON errors—not HTML login redirects. Implementing `AuthenticationEntryPoint` (401 Unauthorized) and `AccessDeniedHandler` (403 Forbidden) keeps your frontend interceptor clean and predictable.",
                "@Component\npublic class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {\n    @Override\n    public void commence(HttpServletRequest req, HttpServletResponse res,\n                         AuthenticationException ex) throws IOException {\n        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);\n        res.setContentType(MediaType.APPLICATION_JSON_VALUE);\n        // Write structured JSON error body\n    }\n}",
                "java",
                "Always differentiate 401 (unauthenticated) from 403 (insufficient role or permission)."
        );

        Quiz q2 = addQuiz(c2, "JWT & Spring Security Exam",
                "Test your command of stateless filter chains, RBAC, password hashing, and HTTP security status codes.", 70, 12);
        addQuestion(q2, "Which session policy configures Spring Security for pure stateless JWT authentication?",
                "STATELESS instructs Spring Security never to create or use an HttpSession.", 2, 1,
                List.of("SessionCreationPolicy.ALWAYS", "SessionCreationPolicy.STATELESS", "SessionCreationPolicy.IF_REQUIRED", "SessionCreationPolicy.NEVER_EXPIRE"), 1);
        addQuestion(q2, "Which HTTP status code should be returned when a valid STUDENT token requests an ADMIN-only endpoint?",
                "The user is authenticated, so the server denies authorization with 403 Forbidden rather than 401 Unauthorized.", 2, 2,
                List.of("401 Unauthorized", "403 Forbidden", "404 Not Found", "500 Internal Server Error"), 1);
        addQuestion(q2, "Before which built-in filter should a custom JwtAuthenticationFilter typically run?",
                "Placing it before UsernamePasswordAuthenticationFilter populates SecurityContextHolder early in the chain.", 1, 3,
                List.of("BasicLogoutFilter", "UsernamePasswordAuthenticationFilter", "DefaultLoginPageGeneratingFilter", "ExceptionTranslationFilter"), 1);

        // --- Course 3: Modern React Interface Craft ---
        Course c3 = createCourse(
                "Modern React Interface Craft",
                "modern-react-interface-craft",
                "Build calm, accessible, and responsive single-page applications with React hooks, routing, and modular CSS.",
                "Learn how to craft React interfaces that feel refined and responsive rather than cluttered. We cover component composition, context-based JWT authentication flows, protected routes, optimistic state updates, and scalable CSS custom-property design systems.",
                "Frontend",
                "Intermediate",
                "/images/course-react-ui.jpg",
                16, 4.8,
                "Build reusable, accessible React components with hooks|Manage JWT session state cleanly using React Context|Guard routes by authentication state and user role|Architect a cohesive CSS custom-property design system",
                instructor2
        );

        CourseModule c3m1 = addMod(c3, "State & Routing Patterns", "Auth contexts, protected routes, and API clients.", 1);
        Lesson c3l1 = addLesson(c3m1, "Centralizing JWT Calls in an API Client", "ARTICLE", 15, 1, null,
                "Scattered `fetch` calls duplicate Authorization headers and error handling. A tiny centralized client module attaches the stored Bearer token, parses JSON responses safely, and surfaces readable backend validation messages consistently across every screen.",
                "export async function apiRequest(path, options = {}) {\n  const token = localStorage.getItem('cadence_token');\n  const headers = { 'Content-Type': 'application/json', ...options.headers };\n  if (token) headers.Authorization = `Bearer ${token}`;\n  const res = await fetch(`/api${path}`, { ...options, headers });\n  if (!res.ok) throw new Error((await res.json()).message || 'Request failed');\n  return res.status === 204 ? null : res.json();\n}",
                "javascript",
                "A single API wrapper keeps JWT header injection and error parsing consistent everywhere."
        );
        addLesson(c3m1, "Role-Gated Routing in React Router", "LAB", 19, 2, null,
                "Always pair backend authorization with clear frontend route guards. While React guards only improve UX (never real security), redirecting guests to `/login` and showing a polite notice for wrong roles eliminates dead-end error screens.",
                "export function ProtectedRoute({ children, allowedRoles }) {\n  const { user, loading } = useAuth();\n  if (loading) return <div className=\"page-loader\">Loading session…</div>;\n  if (!user) return <Navigate to=\"/login\" replace />;\n  if (allowedRoles && !allowedRoles.includes(user.role)) {\n    return <Navigate to=\"/dashboard\" replace />;\n  }\n  return children;\n}",
                "jsx",
                "Treat frontend route guards as UX navigation helpers; enforce real authorization in Spring Boot."
        );
        CourseModule c3m2 = addMod(c3, "Editorial CSS Systems", "Design tokens, typography hierarchy, and fluid layouts.", 2);
        addLesson(c3m2, "Harmonious Tokens with CSS Custom Properties", "ARTICLE", 17, 1, null,
                "Strong visual systems need far fewer colors than most teams pick. Establish one warm paper ground, one crisp card surface, high-contrast ink tones, and a single confident primary accent. Pair an editorial serif display face with a readable sans-serif body font.",
                ":root {\n  --bg: #faf8f4;\n  --surface: #ffffff;\n  --ink: #17191c;\n  --accent: #145a4f;\n  --border: #e4e0d8;\n  --radius-md: 12px;\n}",
                "css",
                "Constrain your palette and spacing tokens to keep every screen cohesive and calm."
        );

        Quiz q3 = addQuiz(c3, "React SPA Architecture Quiz",
                "Verify your mastery of centralized API clients, React Context auth flows, and CSS token systems.", 70, 10);
        addQuestion(q3, "Where should real role-based security be enforced in a React + Spring Boot application?",
                "Frontend code runs in the user's browser and can be modified; Spring Boot must verify the JWT and roles on every request.", 2, 1,
                List.of("Inside React Router route definitions only", "In localStorage flags", "On the Spring Boot backend via Spring Security for every API request", "Inside CSS media queries"), 2);
        addQuestion(q3, "What advantage does a centralized apiRequest wrapper provide?",
                "It attaches Bearer tokens, normalizes JSON parsing, and surfaces structured backend errors in one place.", 1, 2,
                List.of("It bypasses CORS restrictions", "It removes duplication of JWT header injection and error handling", "It replaces MySQL schemas", "It compiles JSX faster"), 1);

        // --- Course 4: MySQL Relational Engineering ---
        Course c4 = createCourse(
                "MySQL 8 Schema & Query Design",
                "mysql-schema-query-design",
                "Model normalized schemas, enforce composite unique constraints, and eliminate slow queries with smart indexing.",
                "Relational databases remain the backbone of trustworthy learning and commerce platforms. Explore 3NF normalization, foreign-key integrity, composite unique indexes for enrollments and progress, EXPLAIN query plans, and safe schema evolution.",
                "Database",
                "Beginner",
                "/images/course-mysql-data.jpg",
                10, 4.7,
                "Model normalized one-to-many and many-to-many relationships|Use composite unique constraints to prevent duplicate rows|Read EXPLAIN plans and design covering B-Tree indexes|Persist UTC timestamps cleanly across regions",
                instructor
        );

        CourseModule c4m1 = addMod(c4, "Relational Modeling", "Constraints, normalization, and integrity.", 1);
        Lesson c4l1 = addLesson(c4m1, "Preventing Duplicates with Unique Constraints", "ARTICLE", 14, 1, null,
                "In an LMS, a learner must never hold two enrollment rows for the same course or two progress records for the same lesson. Relying solely on application `if` checks introduces race conditions under concurrent requests.\n\nA composite unique constraint directly in MySQL guarantees integrity even if two browser tabs submit simultaneously.",
                "CREATE TABLE enrollments (\n  id BIGINT AUTO_INCREMENT PRIMARY KEY,\n  user_id BIGINT NOT NULL,\n  course_id BIGINT NOT NULL,\n  progress_percent INT NOT NULL DEFAULT 0,\n  CONSTRAINT uk_enrollment_user_course UNIQUE (user_id, course_id),\n  FOREIGN KEY (user_id) REFERENCES users(id),\n  FOREIGN KEY (course_id) REFERENCES courses(id)\n);",
                "sql",
                "Enforce uniqueness invariants in MySQL constraints, not only in Java service checks."
        );
        Lesson c4l2 = addLesson(c4m1, "B-Tree Indexing Basics", "LAB", 16, 2, null,
                "Use `EXPLAIN` to inspect whether MySQL performs a full table scan (`type: ALL`) or an efficient index lookup (`type: ref` or `const`). Remember the leftmost-prefix rule for composite indexes.",
                "EXPLAIN SELECT id, progress_percent\nFROM enrollments\nWHERE user_id = 42 AND course_id = 7;",
                "sql",
                "Always validate query plans against realistic row counts using EXPLAIN."
        );

        Quiz q4 = addQuiz(c4, "MySQL Design Fundamentals",
                "Check your grasp of normalization, composite unique constraints, and B-Tree indexing.", 70, 8);
        addQuestion(q4, "Why add a UNIQUE constraint on (user_id, course_id) in the enrollments table?",
                "It protects against race conditions where concurrent requests could create duplicate enrollments.", 2, 1,
                List.of("It automatically drops unused users", "It guarantees a student cannot be enrolled in the same course twice even under concurrency", "It encrypts the progress column", "It disables foreign key checks"), 1);
        addQuestion(q4, "Which MySQL command reveals whether a query uses an index or performs a full table scan?",
                "EXPLAIN displays the optimizer's execution plan including join type and chosen index.", 1, 2,
                List.of("DESCRIBE INDEX", "EXPLAIN", "FLUSH PRIVILEGES", "VACUUM"), 1);

        // --- Course 5: Distributed System Design ---
        Course c5 = createCourse(
                "Pragmatic Distributed System Design",
                "pragmatic-distributed-system-design",
                "Reason calmly about caching, idempotency, backpressure, and service boundaries before scaling.",
                "Designed for engineers graduating from single-node CRUD apps to resilient multi-instance architectures. Learn practical trade-offs around stateless APIs, read replicas, cache invalidation, idempotent writes, and graceful degradation.",
                "Architecture",
                "Advanced",
                "/images/course-system-design.jpg",
                18, 4.9,
                "Design horizontally scalable stateless API tiers|Prevent duplicate side effects with idempotency keys|Evaluate caching strategies and TTL trade-offs|Recognize when a modular monolith beats microservices",
                instructor
        );

        CourseModule c5m1 = addMod(c5, "Scaling Foundations", "Modular monoliths, idempotency, and resilience.", 1);
        addLesson(c5m1, "Start with a Modular Monolith", "ARTICLE", 18, 1, null,
                "Microservices solve organizational bottlenecks—not day-one code quality. A well-structured modular monolith with clear package boundaries (auth, courses, learning, quizzes, certificates) gives you transactional consistency, simpler debugging, and zero network hop overhead while keeping future extraction painless.",
                "com.cadence.lms\n ├── security/      // Stateless JWT authentication\n ├── service/       // Clear domain boundaries\n ├── repository/    // Explicit data access\n └── controller/    // Thin REST surface",
                "text",
                "Keep domain boundaries crisp inside a monolith before introducing distributed network complexity."
        );
        addLesson(c5m1, "Idempotency in Write APIs", "ARTICLE", 15, 2, null,
                "Networks retry requests. Making operations like `enroll`, `markLessonComplete`, and `issueCertificate` idempotent guarantees that repeated calls leave the system in the exact same valid state without duplicate records or errors.",
                "// Calling enroll twice returns the existing Enrollment safely\nreturn enrollmentRepository.findByUserIdAndCourseId(userId, courseId)\n    .orElseGet(() -> enrollmentRepository.save(new Enrollment(user, course)));",
                "java",
                "Design key user mutations to succeed cleanly when retried."
        );

        Quiz q5 = addQuiz(c5, "System Design Readiness Check",
                "Short diagnostic covering idempotency, stateless scaling, and modular monolith boundaries.", 70, 8);
        addQuestion(q5, "What makes an API endpoint idempotent?",
                "Performing the identical request multiple times produces the same final system state as performing it once.", 2, 1,
                List.of("It returns random UUIDs on every call", "Calling it repeatedly yields the same state without duplicate side effects", "It bypasses authentication", "It runs synchronously in a single thread"), 1);

        // --- Course 6: Automated Testing & CI Craft ---
        Course c6 = createCourse(
                "Automated Testing for Spring & React",
                "automated-testing-spring-react",
                "Build fast, trustworthy MockMvc integration tests and security regression suites for full-stack apps.",
                "Confidence to refactor comes from deterministic tests. Learn how to test Spring Security JWT filter chains end-to-end with MockMvc, isolate test runs against H2 in MySQL mode, and verify authorization rules without flaky mocks.",
                "Testing",
                "Intermediate",
                "/images/course-testing-devops.jpg",
                9, 4.8,
                "Write MockMvc integration tests covering full filter chains|Verify 401 and 403 RBAC rules automatically|Test quiz grading logic to guarantee zero answer leaks|Run isolated database tests via Spring profiles",
                instructor2
        );

        CourseModule c6m1 = addMod(c6, "Integration Testing", "Security-aware MockMvc suites.", 1);
        addLesson(c6m1, "Testing JWT Protected Endpoints with MockMvc", "LAB", 20, 1, null,
                "Testing controllers without Spring Security hides real authorization bugs. Using `@SpringBootTest` with `@AutoConfigureMockMvc` and an H2 MySQL-mode profile lets you sign in via `/api/auth/login`, extract the real JWT, and assert 200, 401, and 403 paths reliably in under seconds.",
                "@Test\nvoid studentCannotAccessAdminOverview() throws Exception {\n    String token = loginAs(\"student@cadence.lms\", \"Student123!\");\n    mockMvc.perform(get(\"/api/admin/overview\")\n            .header(\"Authorization\", \"Bearer \" + token))\n        .andExpect(status().isForbidden());\n}",
                "java",
                "Assert both happy paths and unauthorized 401/403 paths in your integration test suite."
        );

        Quiz q6 = addQuiz(c6, "Full-Stack Testing Verification",
                "Confirm your knowledge of MockMvc, profiles, and RBAC regression testing.", 70, 8);
        addQuestion(q6, "Why test JWT-protected routes with @AutoConfigureMockMvc?",
                "It runs requests through the full Spring Security filter chain so misconfigured rules fail fast in CI.", 2, 1,
                List.of("It skips the SecurityFilterChain completely", "It exercises authentication, authorization, and serialization together", "It automatically deploys to production", "It disables JSON validation"), 1);

        // --- Seed Demo Student Progress so Home & Dashboard feel rich immediately ---
        Enrollment e1 = new Enrollment(student, c1);
        e1.setProgressPercent(50);
        e1.setLastLessonId(c1l3.getId());
        enrollmentRepository.save(e1);
        progressRepository.save(new LessonProgress(student, c1l1, true));
        progressRepository.save(new LessonProgress(student, c1l2, true));

        // Complete Course 4 + passing attempt + certificate so learner sees real credential!
        Enrollment e4 = new Enrollment(student, c4);
        e4.setProgressPercent(100);
        e4.setLastLessonId(c4l2.getId());
        e4.setCompletedAt(Instant.now());
        enrollmentRepository.save(e4);
        progressRepository.save(new LessonProgress(student, c4l1, true));
        progressRepository.save(new LessonProgress(student, c4l2, true));

        QuizAttempt passedAttempt = new QuizAttempt();
        passedAttempt.setUser(student);
        passedAttempt.setQuiz(q4);
        passedAttempt.setScorePoints(3);
        passedAttempt.setTotalPoints(3);
        passedAttempt.setScorePercent(100);
        passedAttempt.setPassed(true);
        passedAttempt.setDurationSeconds(94);
        attemptRepository.save(passedAttempt);

        certificateRepository.save(new Certificate("CAD-MYSQL26", student, c4, 100));

        // Also enroll in Course 3 at 33%
        Enrollment e3 = new Enrollment(student, c3);
        e3.setProgressPercent(33);
        e3.setLastLessonId(c3l1.getId());
        enrollmentRepository.save(e3);
        progressRepository.save(new LessonProgress(student, c3l1, true));

        // Bookmark & note
        bookmarkRepository.save(new Bookmark(student, c1l3));
        noteRepository.save(new LessonNote(student, c1l1,
                "Key rule: always map JPA entities into explicit Java record DTOs at the service boundary so sensitive columns never leak."));

        // Sample Q&A Discussions
        discussionRepository.save(new DiscussionPost(c1, student,
                "Should DTOs be Java records or classes with Lombok?",
                "For request and response payloads, immutable Java records work cleanly with Jackson and Jakarta Validation without extra bytecode tooling."));
        discussionRepository.save(new DiscussionPost(c1, instructor,
                "Welcome to Spring Boot 3 Production APIs!",
                "Feel free to share questions about transactional boundaries, MySQL connection pooling, or global exception handling right here."));
        discussionRepository.save(new DiscussionPost(c2, student,
                "How long should JWT access tokens live?",
                "For internal dashboards or study platforms, 15–60 minutes with a refresh strategy or up to 24 hours in local dev setups balances UX and security."));
    }

    private Course createCourse(String title, String slug, String summary, String description,
                                String category, String level, String thumb, int hours, double rating,
                                String outcomes, User instructor) {
        Course c = new Course();
        c.setTitle(title);
        c.setSlug(slug);
        c.setSummary(summary);
        c.setDescription(description);
        c.setCategory(category);
        c.setLevel(level);
        c.setThumbnailUrl(thumb);
        c.setEstimatedHours(hours);
        c.setRating(rating);
        c.setLearningOutcomes(outcomes);
        c.setPublished(true);
        c.setInstructor(instructor);
        return courseRepository.save(c);
    }

    private CourseModule addMod(Course course, String title, String desc, int order) {
        return moduleRepository.save(new CourseModule(title, desc, order, course));
    }

    private Lesson addLesson(CourseModule mod, String title, String type, int minutes, int order,
                             String videoUrl, String content, String code, String lang, String takeaway) {
        Lesson l = new Lesson();
        l.setModule(mod);
        l.setTitle(title);
        l.setContentType(type);
        l.setDurationMinutes(minutes);
        l.setOrderIndex(order);
        l.setVideoUrl(videoUrl);
        l.setContent(content);
        l.setCodeSnippet(code);
        l.setCodeLanguage(lang);
        l.setKeyTakeaway(takeaway);
        return lessonRepository.save(l);
    }

    private Quiz addQuiz(Course course, String title, String desc, int passingPct, int timeLimitMin) {
        Quiz q = new Quiz();
        q.setCourse(course);
        q.setTitle(title);
        q.setDescription(desc);
        q.setPassingScorePercent(passingPct);
        q.setTimeLimitMinutes(timeLimitMin);
        q.setPublished(true);
        return quizRepository.save(q);
    }

    private void addQuestion(Quiz quiz, String prompt, String explanation, int points, int order,
                             List<String> optionTexts, int correctIndex) {
        QuizQuestion qq = new QuizQuestion();
        qq.setQuiz(quiz);
        qq.setPrompt(prompt);
        qq.setExplanation(explanation);
        qq.setPoints(points);
        qq.setOrderIndex(order);
        for (int i = 0; i < optionTexts.size(); i++) {
            qq.getOptions().add(new QuizOption(optionTexts.get(i), i == correctIndex, qq));
        }
        quiz.getQuestions().add(qq);
        quizRepository.save(quiz);
    }
}
