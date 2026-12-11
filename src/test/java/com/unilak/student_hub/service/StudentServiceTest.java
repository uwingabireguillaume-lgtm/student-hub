package com.unilak.student_hub.service;

import com.unilak.student_hub.dto.StudentRequest;
import com.unilak.student_hub.dto.StudentResponse;
import com.unilak.student_hub.exception.BadRequestException;
import com.unilak.student_hub.exception.DuplicateStudentException;
import com.unilak.student_hub.exception.StudentNotFoundException;
import com.unilak.student_hub.model.Student;
import com.unilak.student_hub.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    private StudentRequest request(String email, String regNo) {
        return new StudentRequest("  Jean Claude  ", email, regNo, "Science", "  ", 3);
    }

    @Test
    void create_trimsAndLowercasesAndSaves() {
        when(repository.existsByEmailIgnoreCase("jean@unilak.ac.rw")).thenReturn(false);
        when(repository.existsByRegistrationNumberIgnoreCase("REG-1")).thenReturn(false);
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse response = service.create(request("  Jean@UNILAK.ac.rw ", " REG-1 "));

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(repository).save(captor.capture());
        Student saved = captor.getValue();
        assertEquals("Jean Claude", saved.getFullName());
        assertEquals("jean@unilak.ac.rw", saved.getEmail());
        assertEquals("REG-1", saved.getRegistrationNumber());
        assertNull(saved.getDepartment(), "blank department should be stored as null");
        assertEquals("jean@unilak.ac.rw", response.email());
    }

    @Test
    void create_duplicateEmail_throwsConflict() {
        when(repository.existsByEmailIgnoreCase("jean@unilak.ac.rw")).thenReturn(true);

        assertThrows(DuplicateStudentException.class,
                () -> service.create(request("jean@unilak.ac.rw", "REG-1")));
        verify(repository, never()).save(any());
    }

    @Test
    void create_duplicateRegistrationNumber_throwsConflict() {
        when(repository.existsByEmailIgnoreCase("jean@unilak.ac.rw")).thenReturn(false);
        when(repository.existsByRegistrationNumberIgnoreCase("REG-1")).thenReturn(true);

        assertThrows(DuplicateStudentException.class,
                () -> service.create(request("jean@unilak.ac.rw", "REG-1")));
        verify(repository, never()).save(any());
    }

    @Test
    void getById_missing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.getById(99L));
    }

    @Test
    void update_emailUsedByAnotherStudent_throwsConflict() {
        Student existing = new Student();
        existing.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmailIgnoreCaseAndIdNot("taken@unilak.ac.rw", 1L)).thenReturn(true);

        assertThrows(DuplicateStudentException.class,
                () -> service.update(1L, request("taken@unilak.ac.rw", "REG-1")));
        verify(repository, never()).save(any());
    }

    @Test
    void update_sameStudentKeepingOwnEmail_isAllowed() {
        Student existing = new Student();
        existing.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmailIgnoreCaseAndIdNot("jean@unilak.ac.rw", 1L)).thenReturn(false);
        when(repository.existsByRegistrationNumberIgnoreCaseAndIdNot("REG-1", 1L)).thenReturn(false);
        when(repository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse response = service.update(1L, request("jean@unilak.ac.rw", "REG-1"));

        assertEquals("Jean Claude", response.fullName());
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.delete(5L));
        verify(repository, never()).delete(any());
    }

    @Test
    void search_invalidSortField_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> service.search("", "", 0, 10, "password", "asc"));
    }

    @Test
    void search_invalidDirection_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> service.search("", "", 0, 10, "id", "sideways"));
    }
}
