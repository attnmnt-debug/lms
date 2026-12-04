package com.example.lms.repository;


import com.example.lms.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student AS s LEFT JOIN FETCH s.groups WHERE s.id = :id")
    Optional<Student> findByIdWithGroups(@Param("id") Long id);
}
