package com.example.mafia_spring.Service;

import com.example.mafia_spring.DTO.StudentDTO;
import com.example.mafia_spring.DTO.StudentRequestBody;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface StudentService {

    List<StudentDTO> getAllStudents();

    StudentDTO getStudentById(long id) throws IllegalAccessException;

    StudentDTO createStudent(StudentRequestBody student);

    StudentDTO updateStudent(long id,StudentRequestBody student);

    StudentDTO deleteStudent(long id);
}
