package com.secureelearning.platform.config;

import com.secureelearning.platform.entity.ActivityLog;
import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.CourseMaterial;
import com.secureelearning.platform.entity.Enrollment;
import com.secureelearning.platform.entity.Exam;
import com.secureelearning.platform.entity.ExamAnswer;
import com.secureelearning.platform.entity.ExamResult;
import com.secureelearning.platform.entity.Question;
import com.secureelearning.platform.entity.Role;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.enums.MaterialType;
import com.secureelearning.platform.enums.RoleName;
import com.secureelearning.platform.repository.ActivityLogRepository;
import com.secureelearning.platform.repository.CourseMaterialRepository;
import com.secureelearning.platform.repository.CourseRepository;
import com.secureelearning.platform.repository.EnrollmentRepository;
import com.secureelearning.platform.repository.ExamAnswerRepository;
import com.secureelearning.platform.repository.ExamRepository;
import com.secureelearning.platform.repository.ExamResultRepository;
import com.secureelearning.platform.repository.QuestionRepository;
import com.secureelearning.platform.repository.RoleRepository;
import com.secureelearning.platform.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final CourseMaterialRepository courseMaterialRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ExamResultRepository examResultRepository;
    private final ExamAnswerRepository examAnswerRepository;
    private final ActivityLogRepository activityLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.uploads-dir}")
    private String uploadsDir;

    public DataSeeder(
        RoleRepository roleRepository,
        UserRepository userRepository,
        CourseRepository courseRepository,
        CourseMaterialRepository courseMaterialRepository,
        ExamRepository examRepository,
        QuestionRepository questionRepository,
        EnrollmentRepository enrollmentRepository,
        ExamResultRepository examResultRepository,
        ExamAnswerRepository examAnswerRepository,
        ActivityLogRepository activityLogRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.courseMaterialRepository = courseMaterialRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.examResultRepository = examResultRepository;
        this.examAnswerRepository = examAnswerRepository;
        this.activityLogRepository = activityLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        Role adminRole = role(RoleName.ROLE_ADMIN);
        Role instructorRole = role(RoleName.ROLE_INSTRUCTOR);
        Role studentRole = role(RoleName.ROLE_STUDENT);

        User admin = user("admin", "Platform Admin", "admin@securelearn.local", "Admin@123", Set.of(adminRole));
        User instructor = user("priya", "Dr. Priya Sharma", "priya@securelearn.local", "Instructor@123", Set.of(instructorRole));
        User rahul = user("rahul", "Rahul Kumar", "rahul@securelearn.local", "Student@123", Set.of(studentRole));
        User ananya = user("ananya", "Ananya Verma", "ananya@securelearn.local", "Student@123", Set.of(studentRole));

        Course python = course(
            "PY101",
            "Introduction to Python Programming",
            "Learn Python from scratch. Covers variables, loops, functions, OOP, and file handling. Perfect for beginners who want to start their coding journey.",
            instructor
        );
        Course react = course(
            "REACT201",
            "Web Development with React",
            "Build modern web applications using React. Learn JSX, hooks, state management, and API integration with hands-on projects.",
            instructor
        );
        Course database = course(
            "SQL301",
            "Database Design and SQL",
            "Master relational database design, normalization, SQL queries, joins, indexes, and secure database practices.",
            instructor
        );

        material(python, "Python Variables and Control Flow Notes", MaterialType.PDF, "python-basics-notes.txt");
        material(react, "React Hooks Quick Reference", MaterialType.NOTE, "react-hooks-reference.txt");
        material(database, "SQL Joins Practice Sheet", MaterialType.PDF, "sql-joins-practice.txt");

        Exam pythonQuiz = exam(python, "Python Basics Quiz", 15, 5, true, List.of(
            question("What does len() function return?", "Length of an object", "Last element", "List element", "None", "A", 1),
            question("Which keyword defines a function in Python?", "func", "def", "function", "lambda only", "B", 2),
            question("Which data type stores key-value pairs?", "list", "tuple", "dict", "set", "C", 1),
            question("What is the output type of input()?", "int", "float", "str", "bool", "C", 1)
        ));
        Exam reactTest = exam(react, "React Fundamentals Test", 20, 4, true, List.of(
            question("What is JSX?", "A database language", "A syntax extension for JavaScript", "A package manager", "A CSS framework", "B", 1),
            question("Which hook manages local component state?", "useState", "useRoute", "useServer", "useClass", "A", 1),
            question("Props are used to pass data from parent to child components.", "True", "False", "Only in class components", "Only with Redux", "A", 1),
            question("Which hook runs side effects?", "useMemo", "useEffect", "useRef", "useCallback", "B", 1),
            question("React components must return UI from render logic.", "True", "False", "Only with TypeScript", "Only with Bootstrap", "A", 1)
        ));
        Exam sqlQuiz = exam(database, "SQL Design Quiz", 18, 3, true, List.of(
            question("Which SQL clause filters grouped rows?", "WHERE", "ORDER BY", "HAVING", "LIMIT", "C", 1),
            question("Normalization helps reduce data duplication.", "True", "False", "Only in NoSQL", "Only for indexes", "A", 1),
            question("A primary key uniquely identifies each row.", "True", "False", "Only when nullable", "Only in views", "A", 1)
        ));

        enroll(rahul, python);
        enroll(rahul, react);
        enroll(ananya, python);
        enroll(ananya, database);

        seedResult(rahul, pythonQuiz, List.of("A", "A", "C", "B"), LocalDateTime.now().minusDays(4));
        seedResult(ananya, pythonQuiz, List.of("A", "B", "C", "C"), LocalDateTime.now().minusDays(2));
        seedResult(ananya, sqlQuiz, List.of("C", "A", "A"), LocalDateTime.now().minusDays(1));

        log(admin, "SEED_ADMIN_READY", "Admin account and reports are ready for testing");
        log(instructor, "SEED_COURSES_READY", "Demo courses, materials, and assessments created");
        log(rahul, "SEED_STUDENT_HISTORY", "Rahul has enrollments and a failed quiz attempt for history testing");
        log(ananya, "SEED_STUDENT_HISTORY", "Ananya has enrollments and passed quiz attempts for comparison");
    }

    private Role role(RoleName roleName) {
        return roleRepository.findByName(roleName).orElseGet(() -> {
            Role role = new Role();
            role.setName(roleName);
            return roleRepository.save(role);
        });
    }

    private User user(String username, String fullName, String email, String password, Set<Role> roles) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            User user = new User();
            user.setUsername(username);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setEmailHash(hash(email));
            user.setPassword(passwordEncoder.encode(password));
            user.setRoles(roles);
            return userRepository.save(user);
        });
    }

    private Course course(String code, String title, String description, User instructor) {
        return courseRepository.findAll().stream()
            .filter(existing -> existing.getCourseCode().equals(code))
            .findFirst()
            .orElseGet(() -> {
                Course course = new Course();
                course.setCourseCode(code);
                course.setTitle(title);
                course.setDescription(description);
                course.setInstructor(instructor);
                course.setPublished(true);
                return courseRepository.save(course);
            });
    }

    private void material(Course course, String title, MaterialType type, String fileName) throws Exception {
        boolean exists = courseMaterialRepository.findByCourse(course).stream().anyMatch(material -> material.getTitle().equals(title));
        if (exists) {
            return;
        }
        Path uploadRoot = Path.of(uploadsDir);
        Files.createDirectories(uploadRoot);
        Path target = uploadRoot.resolve(fileName);
        if (!Files.exists(target)) {
            Files.writeString(target, title + System.lineSeparator() + "Sample study material for testing the Secure E-Learning platform.", StandardCharsets.UTF_8);
        }

        CourseMaterial material = new CourseMaterial();
        material.setCourse(course);
        material.setTitle(title);
        material.setMaterialType(type);
        material.setFilePath("/api/files/" + fileName);
        material.setOriginalFileName(fileName);
        courseMaterialRepository.save(material);
    }

    private Exam exam(Course course, String title, int durationMinutes, int passingMarks, boolean randomized, List<QuestionSeed> questionSeeds) {
        return examRepository.findByCourse(course).stream()
            .filter(existing -> existing.getTitle().equals(title))
            .findFirst()
            .orElseGet(() -> {
                Exam exam = new Exam();
                exam.setCourse(course);
                exam.setTitle(title);
                exam.setDurationMinutes(durationMinutes);
                exam.setPassingMarks(passingMarks);
                exam.setRandomizedQuestions(randomized);
                exam.setTotalMarks(questionSeeds.stream().mapToInt(QuestionSeed::marks).sum());
                Exam savedExam = examRepository.save(exam);
                questionSeeds.forEach(seed -> {
                    Question question = new Question();
                    question.setExam(savedExam);
                    question.setQuestionText(seed.text());
                    question.setOptionA(seed.optionA());
                    question.setOptionB(seed.optionB());
                    question.setOptionC(seed.optionC());
                    question.setOptionD(seed.optionD());
                    question.setCorrectOption(seed.correctOption());
                    question.setMarks(seed.marks());
                    questionRepository.save(question);
                });
                return savedExam;
            });
    }

    private QuestionSeed question(String text, String optionA, String optionB, String optionC, String optionD, String correctOption, int marks) {
        return new QuestionSeed(text, optionA, optionB, optionC, optionD, correctOption, marks);
    }

    private void enroll(User student, Course course) {
        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            return;
        }
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollmentRepository.save(enrollment);
    }

    private void seedResult(User student, Exam exam, List<String> selectedOptions, LocalDateTime submittedAt) {
        boolean alreadySeeded = examResultRepository.findByStudent(student).stream()
            .anyMatch(result -> result.getExam().getId().equals(exam.getId()));
        if (alreadySeeded) {
            return;
        }

        List<Question> questions = questionRepository.findByExam(exam);
        ExamResult result = new ExamResult();
        result.setExam(exam);
        result.setStudent(student);
        result.setSubmittedAt(submittedAt);
        result.setTotalQuestions(questions.size());
        ExamResult savedResult = examResultRepository.save(result);

        int score = 0;
        int correctAnswers = 0;
        for (int index = 0; index < questions.size(); index++) {
            Question question = questions.get(index);
            String selectedOption = index < selectedOptions.size() ? selectedOptions.get(index) : "";
            boolean correct = question.getCorrectOption().equalsIgnoreCase(selectedOption);
            if (correct) {
                score += question.getMarks();
                correctAnswers++;
            }
            ExamAnswer answer = new ExamAnswer();
            answer.setResult(savedResult);
            answer.setQuestion(question);
            answer.setSelectedOption(selectedOption);
            answer.setCorrect(correct);
            examAnswerRepository.save(answer);
        }

        savedResult.setScore(score);
        savedResult.setCorrectAnswers(correctAnswers);
        savedResult.setPercentage(exam.getTotalMarks() == 0 ? 0 : Math.round(((score * 100.0) / exam.getTotalMarks()) * 100.0) / 100.0);
        savedResult.setPassed(score >= exam.getPassingMarks());
        examResultRepository.save(savedResult);
    }

    private void log(User user, String action, String description) {
        boolean exists = activityLogRepository.findTop20ByOrderByCreatedAtDesc().stream()
            .anyMatch(log -> log.getAction().equals(action) && log.getDescription().equals(description));
        if (exists) {
            return;
        }
        ActivityLog activityLog = new ActivityLog();
        activityLog.setUser(user);
        activityLog.setAction(action);
        activityLog.setDescription(description);
        activityLog.setIpAddress("127.0.0.1");
        activityLogRepository.save(activityLog);
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(value.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash value", ex);
        }
    }

    private record QuestionSeed(
        String text,
        String optionA,
        String optionB,
        String optionC,
        String optionD,
        String correctOption,
        int marks
    ) {}
}
