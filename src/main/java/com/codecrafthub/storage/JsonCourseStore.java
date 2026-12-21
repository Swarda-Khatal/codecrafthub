package com.codecrafthub.storage;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.nio.file.Path;
import java.util.List;



import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import com.codecrafthub.model.Course;
import com.codecrafthub.storage.JsonCourseStore.CourseStorageException;
import com.codecrafthub.storage.JsonCourseStore.StoreData;


@Component
public class JsonCourseStore {

    private final JsonMapper jsonMapper;
    private final Validator validator;
    private final Path filePath;

    public JsonCourseStore(
            JsonMapper jsonMapper,
            Validator validator,
            @Value("${app.courses-file:./courses.json}")
            String storagePath) {
                // Use Spring Boot's configured Jackson mapper.
        this.jsonMapper = jsonMapper;
        this.validator = validator;
        this.filePath = Path.of(storagePath).toAbsolutePath().normalize();

        initialize();
    }

    private void initialize() {
        try {
            Files.createDirectories(filePath.getParent());

            if (Files.notExists(filePath)) {
                save(new StoreData(1L, List.of()));
            }

            // Fail startup rather than overwrite an existing corrupt file.
            load();
        }catch (IOException exception) {
            throw new CourseStorageException(
                "Could not initialize course storage.",
                exception
            );
        }
    }

    /**
     * Reads the complete file.
     *
     * A missing or corrupt file after startup is treated as an error,
     * rather than silently returning an empty course list.
     */
    public synchronized StoreData load() {
        try {
            byte[] json = Files.readAllBytes(filePath);
             StoreData data = jsonMapper.readValue(
                json,
                StoreData.class
            );

            validate(data);
            return data;
        }catch (IOException | RuntimeException exception) {
            throw new CourseStorageException(
                "Could not read course data.",
                exception
            );
        }
    }

     /**
     * Replaces the complete file with the supplied data.
     */
    public synchronized void save(StoreData data) {
        Path temporaryFile = null;

        try {
            validate(data);

            // Serialize before modifying any files.
            byte[] json = jsonMapper
                .writerWithDefaultPrettyPrinter()
                .writeValueAsBytes(data);

            // Keep the temporary file on the same file system.
            temporaryFile = Files.createTempFile(
                filePath.getParent(),
                "courses-",
                ".tmp"
            );
            Files.write(temporaryFile, json);

            try {
                Files.move(
                    temporaryFile,
                    filePath,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                // Fallback when the file system cannot replace atomically.
                Files.move(
                    temporaryFile,
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }
        }catch (IOException | RuntimeException exception) {
            throw new CourseStorageException(
                "Could not save course data.",
                exception
            );
        }finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // Do not hide the original failure if cleanup fails.
                }
            }
        }
    }

    private void validate(StoreData data) {
        if (data == null
                || data.nextId() < 1
                || data.courses() == null) {

            throw new IllegalStateException(
                "Invalid course storage structure."
            );
        }
        Set<Long> usedIds = new HashSet<>();

        for (Course course : data.courses()) {
            if (course == null) {
                throw new IllegalStateException(
                    "Course storage contains a null course."
                );
            }
            // Reuse the model's Jakarta validation annotations.
            if (!validator.validate(course).isEmpty()) {
                throw new IllegalStateException(
                    "Course storage contains invalid course fields."
                );
            }
            if (course.id() == null
                    || course.id() < 1
                    || course.id() >= data.nextId()
                    || !usedIds.add(course.id())
                    || course.createdAt() == null) {

                throw new IllegalStateException(
                    "Course storage contains invalid IDs or timestamps."
                );
            }
        }
    }



    public static class CourseStorageException extends RuntimeException {

        public CourseStorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Persist the counter so deleted IDs are not reused after a restart.
     */
    public record StoreData(
        @JsonProperty("next_id") long nextId,
        List<Course> courses
    ) {
        public StoreData {
            // Prevent callers from modifying the stored list accidentally.
            if (courses != null) {
                courses = List.copyOf(courses);
            }
        }
    }
    
}
