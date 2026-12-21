package com.edunest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record TeacherSignupRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Email @Size(max = 150) String email,
    @Schema(accessMode = Schema.AccessMode.WRITE_ONLY) @NotBlank @Size(min = 8, max = 72) String password,
    @Size(max = 150) String qualification,
    @Size(max = 150) String expertise,
    @PositiveOrZero Integer experience,
    @Size(max = 5000) String bio
) {}
