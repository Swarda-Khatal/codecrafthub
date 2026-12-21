package com.codecrafthub.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.codecrafthub.model.Course;
import com.codecrafthub.storage.JsonCourseStore;
import com.codecrafthub.storage.JsonCourseStore.CourseStorageException;
import com.codecrafthub.storage.JsonCourseStore.StoreData;

@Service
public class CourseService {

    private final JsonCourseStore courseStore;

    public CourseService(JsonCourseStore courseStore) {
        this.courseStore = courseStore;
    }

    /*
     * Synchronize the entire read-modify-write operation.
     * Synchronizing only load() and save() would still allow lost updates.
     */
    public synchronized Course create(Course request) {
        StoreData data = courseStore.load();

        if (data.nextId() == Long.MAX_VALUE) {
            throw new CourseStorageException(
                "No more course IDs are available.",
                new IllegalStateException("Course ID sequence exhausted.")
            );
        }
        // Always generate server-managed fields ourselves.
        Course created = new Course(
            data.nextId(),
            request.name(),
            request.description(),
            request.targetDate(),
            request.status(),
            Instant.now()
        );

        List<Course> courses = new ArrayList<>(data.courses());
        courses.add(created);

        // Return success only after the file has been saved.
        courseStore.save(
            new StoreData(data.nextId() + 1, courses)
        );

        return created;
    }

    public synchronized List<Course> findAll() {
        return List.copyOf(courseStore.load().courses());
    }

    public synchronized Course findById(long id) {
        return findCourse(courseStore.load().courses(), id);
    }

    public synchronized Course update(long id, Course request) {
        StoreData data = courseStore.load();
        List<Course> courses = new ArrayList<>(data.courses());

        Course existing = findCourse(courses, id);

        // PUT replaces editable fields while preserving ID and creation time.
        Course updated = new Course(
            existing.id(),
            request.name(),
            request.description(), 
            request.targetDate(),
            request.status(),
            existing.createdAt()
        );

        for (int index = 0; index < courses.size(); index++) {
            if (courses.get(index).id().longValue() == id) {
                courses.set(index, updated);
                break;
            }
        }
         courseStore.save(new StoreData(data.nextId(), courses));

        return updated;
    }

    public synchronized void delete(long id) {
        StoreData data = courseStore.load();
        List<Course> courses = new ArrayList<>(data.courses());

        // Throw 404 if the course does not exist.
        Course existing = findCourse(courses, id);
        courses.remove(existing);

        // Preserve the counter so deleted IDs are never reused.
        courseStore.save(new StoreData(data.nextId(), courses));
    }

    private Course findCourse(List<Course> courses, long id) {
        return courses.stream()
            .filter(course -> course.id().longValue() == id)
            .findFirst()
            .orElseThrow(() -> new CourseNotFoundException(id));
    }

    // Nested to avoid requiring another exception source file.
    public static class CourseNotFoundException extends RuntimeException {

        public CourseNotFoundException(long id) {
            super("Course with id " + id + " was not found.");
        }
    }
    
}
