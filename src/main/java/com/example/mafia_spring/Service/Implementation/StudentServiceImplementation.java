package com.example.mafia_spring.Service.Implementation;

import com.example.mafia_spring.DTO.StudentDTO;
import com.example.mafia_spring.DTO.StudentRequestBody;
import com.example.mafia_spring.Entity.Student;
import com.example.mafia_spring.Repository.StudentRepository;
import com.example.mafia_spring.Service.StudentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImplementation implements StudentService {

    private final StudentRepository studentRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<StudentDTO> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(student -> modelMapper.map(student, StudentDTO.class))
                .toList();
    }

    @Override
    public StudentDTO getStudentById(long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        return modelMapper.map(student, StudentDTO.class);
    }

    @Override
    public StudentDTO createStudent(StudentRequestBody studentRequestBody) {
        Student newStudent = modelMapper.map(studentRequestBody, Student.class);
        Student saved = studentRepository.save(newStudent);

        return modelMapper.map(saved, StudentDTO.class);
    }

    @Override
    public StudentDTO updateStudent(long id, StudentRequestBody studentRequestBody) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (studentRequestBody.getName() != null) {
            existing.setName(studentRequestBody.getName());
        }

        if (studentRequestBody.getBranch() != null) {
            existing.setBranch(studentRequestBody.getBranch());
        }

        Student updated = studentRepository.save(existing);

        return modelMapper.map(updated, StudentDTO.class);
    }

    @Override
    public StudentDTO deleteStudent(long id) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        studentRepository.delete(existing);

        return modelMapper.map(existing, StudentDTO.class);
    }
}