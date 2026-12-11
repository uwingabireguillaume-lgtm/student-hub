package com.unilak.student_hub.repository;

import com.unilak.student_hub.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    boolean existsByRegistrationNumberIgnoreCaseAndIdNot(String registrationNumber, Long id);

    /**
     * Search by text (name, email or registration number) and/or faculty.
     * An empty string means "no filter" for that parameter.
     */
    @Query("""
            select s from Student s
            where (:faculty = '' or lower(s.faculty) = lower(:faculty))
              and (:q = ''
                   or lower(s.fullName) like lower(concat('%', :q, '%'))
                   or lower(s.email) like lower(concat('%', :q, '%'))
                   or lower(s.registrationNumber) like lower(concat('%', :q, '%')))
            """)
    Page<Student> search(@Param("q") String q,
                         @Param("faculty") String faculty,
                         Pageable pageable);
}
