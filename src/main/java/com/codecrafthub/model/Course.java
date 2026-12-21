package com.codecrafthub.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.OptBoolean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record Course(
    // UUID id,
    // String name,
    // String description,
    // LocalDate targetCompletionDate,

    // The service generates this value when creating a course.
    Long id,

    @NotBlank(message = "name is required and must not be blank")
    String name,

    @NotBlank(message = "description is required and must not be blank")
    String description,

    // Map the Java name targetDate to target_date in JSON.
    @NotNull(message = "target_date is required")
    @JsonProperty("target_date")
    @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = "uuuu-MM-dd",
        lenient = OptBoolean.FALSE
    )
    LocalDate targetDate,

    // CourseStatus status
    // @Pattern matches the entire string, including case and spaces.
    @NotBlank(message = "status is required")
    @Pattern(
        regexp = "Not Started|In Progress|Completed",
        message = "status must be exactly one of: "
            + "\"Not Started\", \"In Progress\", \"Completed\""
    )
     String status,

    // The service generates this timestamp and preserves it during updates.
    @JsonProperty("created_at")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    Instant createdAt
) {
}