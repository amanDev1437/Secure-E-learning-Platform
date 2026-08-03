package com.secureelearning.platform.service;

import com.secureelearning.platform.dto.CourseRequest;
import com.secureelearning.platform.dto.CourseResponse;
import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.CourseMaterial;
import com.secureelearning.platform.entity.Enrollment;
import com.secureelearning.platform.entity.Exam;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.enums.MaterialType;
import com.secureelearning.platform.repository.CourseMaterialRepository;
import com.secureelearning.platform.repository.CourseRepository;
import com.secureelearning.platform.repository.EnrollmentRepository;
import com.secureelearning.platform.repository.ExamRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseMaterialRepository courseMaterialRepository;
    private final ExamRepository examRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    @Value("${app.uploads-dir}")
    private String uploadsDir;

    public CourseService(
        CourseRepository courseRepository,
        CourseMaterialRepository courseMaterialRepository,
        ExamRepository examRepository,
        EnrollmentRepository enrollmentRepository,
        ActivityLogService activityLogService
    ) {
        this.courseRepository = courseRepository;
        this.courseMaterialRepository = courseMaterialRepository;
        this.examRepository = examRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request, User instructor, HttpServletRequest httpRequest) {
        Course course = new Course();
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setCourseCode(request.courseCode());
        course.setPublished(request.published());
        course.setInstructor(instructor);
        Course saved = courseRepository.save(course);
        activityLogService.log(instructor, "COURSE_CREATE", "Created course " + saved.getTitle(), httpRequest.getRemoteAddr());
        return toResponse(saved, instructor);
    }

    public List<CourseResponse> listCourses() {
        return listCoursesFor(null);
    }

    public List<CourseResponse> listCoursesFor(User viewer) {
        return courseRepository.findAll().stream().map(course -> toResponse(course, viewer)).toList();
    }

    public CourseResponse getCourse(Long id) {
        return getCourseFor(id, null);
    }

    public CourseResponse getCourseFor(Long id, User viewer) {
        return toResponse(courseRepository.findById(id).orElseThrow(), viewer);
    }

    public List<CourseResponse> enrolledCourses(User student) {
        return enrollmentRepository.findByStudentOrderByCreatedAtDesc(student).stream()
            .map(enrollment -> toResponse(enrollment.getCourse(), student))
            .toList();
    }

    @Transactional
    public CourseResponse enroll(Long courseId, User student, HttpServletRequest httpRequest) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        if (!enrollmentRepository.existsByStudentAndCourse(student, course)) {
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(student);
            enrollment.setCourse(course);
            enrollmentRepository.save(enrollment);
            activityLogService.log(student, "COURSE_ENROLL", "Enrolled in " + course.getTitle(), httpRequest.getRemoteAddr());
        }
        return toResponse(course, student);
    }

    @Transactional
    public CourseResponse unenroll(Long courseId, User student, HttpServletRequest httpRequest) {
        Course course = courseRepository.findById(courseId).orElseThrow();
        enrollmentRepository.findByStudentAndCourse(student, course).ifPresent(enrollment -> {
            enrollmentRepository.delete(enrollment);
            activityLogService.log(student, "COURSE_UNENROLL", "Unenrolled from " + course.getTitle(), httpRequest.getRemoteAddr());
        });
        return toResponse(course, student);
    }

    @Transactional
    public CourseResponse uploadMaterial(
        Long courseId,
        String title,
        MaterialType materialType,
        MultipartFile file,
        User actor,
        HttpServletRequest httpRequest
    ) throws IOException {
        Course course = courseRepository.findById(courseId).orElseThrow();
        Path uploadRoot = Path.of(uploadsDir);
        Files.createDirectories(uploadRoot);
        String storedName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        Path target = uploadRoot.resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        CourseMaterial material = new CourseMaterial();
        material.setCourse(course);
        material.setTitle(title);
        material.setMaterialType(materialType);
        material.setFilePath("/api/files/" + storedName);
        material.setOriginalFileName(file.getOriginalFilename());
        courseMaterialRepository.save(material);
        activityLogService.log(actor, "MATERIAL_UPLOAD", "Uploaded material to " + course.getTitle(), httpRequest.getRemoteAddr());
        return toResponse(course, actor);
    }

    public Path resolveMaterialPath(String fileName) {
        return Path.of(uploadsDir).resolve(fileName);
    }

    private CourseResponse toResponse(Course course, User viewer) {
        List<CourseResponse.MaterialResponse> materials = courseMaterialRepository.findByCourse(course).stream()
            .map(material -> new CourseResponse.MaterialResponse(
                material.getId(),
                material.getTitle(),
                material.getMaterialType().name(),
                material.getFilePath(),
                material.getOriginalFileName()
            ))
            .toList();

        List<CourseResponse.ExamSummary> exams = examRepository.findByCourse(course).stream()
            .map(exam -> new CourseResponse.ExamSummary(exam.getId(), exam.getTitle(), exam.getDurationMinutes(), exam.getTotalMarks()))
            .toList();

        boolean enrolled = viewer != null && enrollmentRepository.existsByStudentAndCourse(viewer, course);

        return new CourseResponse(
            course.getId(),
            course.getTitle(),
            course.getDescription(),
            course.getCourseCode(),
            course.getInstructor().getFullName(),
            course.isPublished(),
            materials,
            exams,
            enrollmentRepository.countByCourse(course),
            enrolled,
            course.getCreatedAt()
        );
    }
}
