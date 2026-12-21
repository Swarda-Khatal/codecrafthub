package com.codecrafthub.dto;

import java.time.LocalDate;

import com.codecrafthub.model.CourseStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Valid
public record CourseRequest(
    @NotBlank String name,
    String description,
    @NotNull LocalDate targetCompletionDate,
    @NotNull CourseStatus status
) {
}