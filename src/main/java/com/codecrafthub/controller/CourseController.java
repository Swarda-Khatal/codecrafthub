package com.codecrafthub.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.codecrafthub.model.Course;
import com.codecrafthub.service.CourseService;

import jakarta.validation.Valid;

//http://localhost:8080/api/courses

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService service) {
        this.courseService = service;
    }

    /**
     * POST /api/courses
     * Validates the request and creates a course.
     */
    @PostMapping
    public ResponseEntity<Course> createCourse(
            @Valid @RequestBody Course request) {

        Course created = courseService.create(request);
        // Return 201 Created with the new resource's URL.
        URI location = URI.create("/api/courses/" + created.id());

        return ResponseEntity
            .created(location)
            .body(created);
    }

    /**
     * GET /api/courses
     * Returns an empty JSON array when no courses exist.
     */
    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.findAll());
    }

    /**
     * GET /api/courses/{id}
     * Example: GET /api/courses/1
     */
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(
            @PathVariable("id") long id) {

        return ResponseEntity.ok(courseService.findById(id));
    }

    /**
     * PUT /api/courses/{id}
     * All editable fields are required.
     * The service preserves the original id and created_at.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(
            @PathVariable("id") long id,
            @Valid @RequestBody Course request) {
                Course updated = courseService.update(id, request);

        return ResponseEntity.ok(updated);
    }


     /**
     * DELETE /api/courses/{id}
     * Returns 204 No Content after successful deletion.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(
            @PathVariable("id") long id) {

        courseService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
}
