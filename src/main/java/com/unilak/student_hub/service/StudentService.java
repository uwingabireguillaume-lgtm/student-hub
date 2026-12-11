package com.unilak.student_hub.service;

import com.unilak.student_hub.dto.PageResponse;
import com.unilak.student_hub.dto.StudentRequest;
import com.unilak.student_hub.dto.StudentResponse;
import com.unilak.student_hub.exception.BadRequestException;
import com.unilak.student_hub.exception.DuplicateStudentException;
import com.unilak.student_hub.exception.StudentNotFoundException;
import com.unilak.student_hub.model.Student;
import com.unilak.student_hub.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id", "fullName", "email", "registrationNumber",
            "faculty", "department", "yearOfStudy", "createdAt");

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        String email = normalizeEmail(request.email());
        String regNo = clean(request.registrationNumber());

        if (repository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateStudentException("A student with email '" + email + "' already exists");
        }
        if (repository.existsByRegistrationNumberIgnoreCase(regNo)) {
            throw new DuplicateStudentException(
                    "A student with registration number '" + regNo + "' already exists");
        }

        Student student = new Student();
        apply(student, request, email, regNo);
        return StudentResponse.from(repository.save(student));
    }

    public StudentResponse getById(Long id) {
        return StudentResponse.from(findOrThrow(id));
    }

    public PageResponse<StudentResponse> search(String q, String faculty, int page, int size,
                                                String sortBy, String direction) {
        String sortField = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
        if (!SORTABLE_FIELDS.contains(sortField)) {
            throw new BadRequestException("Cannot sort by '" + sortField + "'. Allowed: "
                    + String.join(", ", new java.util.TreeSet<>(SORTABLE_FIELDS)));
        }

        Sort.Direction dir;
        if (direction == null || direction.isBlank() || direction.equalsIgnoreCase("asc")) {
            dir = Sort.Direction.ASC;
        } else if (direction.equalsIgnoreCase("desc")) {
            dir = Sort.Direction.DESC;
        } else {
            throw new BadRequestException("Direction must be 'asc' or 'desc'");
        }

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Page<Student> result = repository.search(
                clean(q), clean(faculty),
                PageRequest.of(safePage, safeSize, Sort.by(dir, sortField)));
        return PageResponse.from(result, StudentResponse::from);
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = findOrThrow(id);
        String email = normalizeEmail(request.email());
        String regNo = clean(request.registrationNumber());

        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateStudentException("A student with email '" + email + "' already exists");
        }
        if (repository.existsByRegistrationNumberIgnoreCaseAndIdNot(regNo, id)) {
            throw new DuplicateStudentException(
                    "A student with registration number '" + regNo + "' already exists");
        }

        apply(student, request, email, regNo);
        return StudentResponse.from(repository.save(student));
    }

    @Transactional
    public void delete(Long id) {
        Student student = findOrThrow(id);
        repository.delete(student);
    }

    // ---------- helpers ----------

    private Student findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void apply(Student student, StudentRequest r, String email, String regNo) {
        student.setFullName(clean(r.fullName()));
        student.setEmail(email);
        student.setRegistrationNumber(regNo);
        student.setFaculty(emptyToNull(clean(r.faculty())));
        student.setDepartment(emptyToNull(clean(r.department())));
        student.setYearOfStudy(r.yearOfStudy());
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeEmail(String email) {
        return clean(email).toLowerCase(Locale.ROOT);
    }

    private String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }
}
