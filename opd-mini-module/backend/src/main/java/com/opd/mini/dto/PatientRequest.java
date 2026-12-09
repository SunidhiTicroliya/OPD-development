package com.opd.mini.dto;

import jakarta.validation.constraints.*;

public record PatientRequest(
        @NotBlank(message = "Patient name is required")
        @Size(max = 120, message = "Name must be at most 120 characters")
        String name,

        @NotBlank(message = "Gender is required")
        @Pattern(regexp = "Male|Female|Other", message = "Gender must be Male, Female, or Other")
        String gender,

        @NotNull(message = "Age is required")
        @Min(value = 0, message = "Age must be 0 or greater")
        @Max(value = 150, message = "Age must be 150 or less")
        Integer age,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9+\\-\\s]{7,15}$", message = "Enter a valid phone number (7-15 digits)")
        String phone
) {}
