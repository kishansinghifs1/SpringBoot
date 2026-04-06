package com.example.mafia_spring.Controller;

import com.example.mafia_spring.DTO.StudentDTO;
import com.example.mafia_spring.DTO.StudentRequestBody;
import com.example.mafia_spring.Service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/health")
    public ResponseEntity<String> healthy(){
        return ResponseEntity.status(HttpStatus.OK).body("The Service Is Alive");
    }

    @GetMapping("/")
    public ResponseEntity<List<StudentDTO>> getStudent(){
        return ResponseEntity.status(HttpStatus.OK).body(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable long id) throws IllegalAccessException{
        return ResponseEntity.status(HttpStatus.OK).body(studentService.getStudentById(id));
    }

    @PostMapping("/")
    public ResponseEntity<StudentDTO> addStudent(@Valid @RequestBody StudentRequestBody student){
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(student));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(@PathVariable long id , @Valid @RequestBody StudentRequestBody student){
        return ResponseEntity.status(HttpStatus.OK).body(studentService.updateStudent(id,student));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<StudentDTO> deleteStudent(@PathVariable long id ){
        return ResponseEntity.status(HttpStatus.OK).body(studentService.deleteStudent(id));
    }

}
