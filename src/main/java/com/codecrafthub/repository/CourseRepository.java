package com.codecrafthub.repository;

import org.springframework.stereotype.Repository;

import com.codecrafthub.model.Course;
// import com.fasterxml.jackson.core.type.TypeReference;
// import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CourseRepository  {

    // private final ObjectMapper objectMapper;
    // private final Path file;

    // public CourseRepository(
    //         ObjectMapper objectMapper,
    //         @Value("${app.courses-file}") String filePath
    // ) throws IOException {
    //     this.objectMapper = objectMapper;
    //     this.file = Path.of(filePath).toAbsolutePath();

    //     Files.createDirectories(file.getParent());

    //     if (Files.notExists(file)) {
    //         Files.writeString(file, "[]");
    //     }
    // }

    //  public List<Course> findAll() throws IOException {
    //     return objectMapper.readValue(
    //         file.toFile(),
    //         new TypeReference<ArrayList<Course>>() {}
    //     );
    // }

    // public void saveAll(List<Course> courses) throws IOException {
    //     objectMapper.writerWithDefaultPrettyPrinter()
    //         .writeValue(file.toFile(), courses);
    // }

    
}
