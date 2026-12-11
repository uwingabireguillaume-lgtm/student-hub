package com.unilak.student_hub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Data the client sends to create or update a student. */
public record StudentRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 150, message = "Full name must not exceed 150 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @NotBlank(message = "Registration number is required")
        @Size(max = 50, message = "Registration number must not exceed 50 characters")
        String registrationNumber,

        @Size(max = 100, message = "Faculty must not exceed 100 characters")
        String faculty,

        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @Min(value = 1, message = "Year of study must be at least 1")
        @Max(value = 6, message = "Year of study must not exceed 6")
        Integer yearOfStudy
) {
}
