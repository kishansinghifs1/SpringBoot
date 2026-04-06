package com.example.mafia_spring.Repository;

import com.example.mafia_spring.Entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student,Long> {

}
