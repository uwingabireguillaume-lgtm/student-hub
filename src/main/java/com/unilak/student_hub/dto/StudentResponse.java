package com.unilak.student_hub.dto;

import com.unilak.student_hub.model.Student;

import java.time.LocalDateTime;

/** Data the API sends back to the client. */
public record StudentResponse(
        Long id,
        String fullName,
        String email,
        String registrationNumber,
        String faculty,
        String department,
        Integer yearOfStudy,
        LocalDateTime createdAt
) {
    public static StudentResponse from(Student s) {
        return new StudentResponse(
                s.getId(),
                s.getFullName(),
                s.getEmail(),
                s.getRegistrationNumber(),
                s.getFaculty(),
                s.getDepartment(),
                s.getYearOfStudy(),
                s.getCreatedAt());
    }
}
