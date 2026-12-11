package com.unilak.student_hub.controller;

import com.unilak.student_hub.dto.StudentRequest;
import com.unilak.student_hub.dto.StudentResponse;
import com.unilak.student_hub.exception.DuplicateStudentException;
import com.unilak.student_hub.exception.GlobalExceptionHandler;
import com.unilak.student_hub.exception.StudentNotFoundException;
import com.unilak.student_hub.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Plain MockMvc test (no Spring context) so it stays fast and independent of Spring Boot test packages. */
@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    @Mock
    private StudentService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new StudentController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private static final String VALID_JSON = """
            {
              "fullName": "Jean Claude",
              "email": "jean@unilak.ac.rw",
              "registrationNumber": "REG-1",
              "faculty": "Science",
              "department": "Software Engineering",
              "yearOfStudy": 4
            }
            """;

    private StudentResponse sample() {
        return new StudentResponse(1L, "Jean Claude", "jean@unilak.ac.rw", "REG-1",
                "Science", "Software Engineering", 4, LocalDateTime.now());
    }

    @Test
    void create_valid_returns201WithLocation() throws Exception {
        when(service.create(any(StudentRequest.class))).thenReturn(sample());

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(result -> assertTrue(
                        result.getResponse().getHeader("Location").endsWith("/api/students/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("jean@unilak.ac.rw"));
    }

    @Test
    void create_invalidEmailAndBlankName_returns400WithFieldErrors() throws Exception {
        String bad = """
                {"fullName": "", "email": "not-an-email", "registrationNumber": "REG-1"}
                """;

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content("{ nope"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_duplicate_returns409() throws Exception {
        when(service.create(any(StudentRequest.class)))
                .thenThrow(new DuplicateStudentException("A student with email 'x' already exists"));

        mockMvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void get_missing_returns404() throws Exception {
        when(service.getById(eq(42L))).thenThrow(new StudentNotFoundException(42L));

        mockMvc.perform(get("/api/students/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with id 42 was not found"));
    }

    @Test
    void get_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get("/api/students/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_existing_returns204() throws Exception {
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new StudentNotFoundException(7L)).when(service).delete(7L);

        mockMvc.perform(delete("/api/students/7"))
                .andExpect(status().isNotFound());
    }
}
