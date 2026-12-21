package com.edunest.dto;

import com.edunest.entity.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CourseRequest(
    @NotBlank @Size(max = 150) @Schema(example = "Intro to SQL") String title,
    @Size(max = 10000) @Schema(example = "Learn queries and joins.") String description,
    @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2)
    @Schema(description = "Zero for a free course. A positive amount for a paid course.", example = "0.00")
    BigDecimal price,
    @Size(max = 50) @Schema(example = "3 hours") String duration,
    @Schema(description = "Defaults to DRAFT on creation. Omit on update to keep the current status.")
    CourseStatus status
) {}
