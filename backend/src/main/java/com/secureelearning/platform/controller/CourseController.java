package com.secureelearning.platform.controller;

import com.secureelearning.platform.dto.CourseRequest;
import com.secureelearning.platform.dto.CourseResponse;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.enums.MaterialType;
import com.secureelearning.platform.service.AuthService;
import com.secureelearning.platform.service.CourseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
import java.util.List;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping
public class CourseController {

    private final CourseService courseService;
    private final AuthService authService;

    public CourseController(CourseService courseService, AuthService authService) {
        this.courseService = courseService;
        this.authService = authService;
    }

    @GetMapping("/courses")
    public ResponseEntity<List<CourseResponse>> listCourses(Principal principal) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.listCoursesFor(user));
    }

    @GetMapping("/courses/enrolled")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<CourseResponse>> enrolledCourses(Principal principal) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.enrolledCourses(user));
    }

    @GetMapping("/courses/{id}")
    public ResponseEntity<CourseResponse> getCourse(@PathVariable Long id, Principal principal) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.getCourseFor(id, user));
    }

    @PostMapping("/courses/{id}/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseResponse> enrollCourse(
        @PathVariable Long id,
        Principal principal,
        HttpServletRequest httpRequest
    ) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.enroll(id, user, httpRequest));
    }

    @DeleteMapping("/courses/{id}/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CourseResponse> unenrollCourse(
        @PathVariable Long id,
        Principal principal,
        HttpServletRequest httpRequest
    ) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.unenroll(id, user, httpRequest));
    }

    @PostMapping("/courses")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<CourseResponse> createCourse(
        @Valid @RequestPart("payload") CourseRequest request,
        Principal principal,
        HttpServletRequest httpRequest
    ) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.createCourse(request, user, httpRequest));
    }

    @PostMapping("/courses/{id}/materials")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<CourseResponse> uploadMaterial(
        @PathVariable Long id,
        @RequestParam String title,
        @RequestParam MaterialType materialType,
        @RequestParam("file") MultipartFile file,
        Principal principal,
        HttpServletRequest httpRequest
    ) throws IOException {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(courseService.uploadMaterial(id, title, materialType, file, user, httpRequest));
    }

    @GetMapping("/files/{fileName}")
    public ResponseEntity<Resource> serveMaterial(@PathVariable String fileName) throws IOException {
        Path path = courseService.resolveMaterialPath(fileName);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }
        Resource resource = new FileSystemResource(path);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + path.getFileName() + "\"")
            .body(resource);
    }
}
