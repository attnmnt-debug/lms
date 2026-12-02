package com.example.lms.repository;

import com.example.lms.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT g FROM Group AS g LEFT JOIN FETCH g.students WHERE g.id = :id")
    Optional<Group> findByIdWithStudents(@Param("id") Long id);
}
