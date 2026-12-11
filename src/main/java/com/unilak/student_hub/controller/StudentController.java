package com.unilak.student_hub.controller;

import com.unilak.student_hub.dto.PageResponse;
import com.unilak.student_hub.dto.StudentRequest;
import com.unilak.student_hub.dto.StudentResponse;
import com.unilak.student_hub.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    /** POST /api/students  ->  201 Created */
    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /**
     * GET /api/students?q=jean&faculty=Science&page=0&size=10&sortBy=fullName&direction=asc
     * All parameters are optional.
     */
    @GetMapping
    public PageResponse<StudentResponse> list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String faculty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return service.search(q, faculty, page, size, sortBy, direction);
    }

    /** GET /api/students/{id} */
    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable Long id) {
        return service.getById(id);
    }

    /** PUT /api/students/{id} */
    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return service.update(id, request);
    }

    /** DELETE /api/students/{id}  ->  204 No Content */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
