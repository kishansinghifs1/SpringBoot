package com.example.mafia_spring.Controller;

import com.example.mafia_spring.DTO.StudentDTO;
import com.example.mafia_spring.DTO.StudentRequestBody;
import com.example.mafia_spring.Service.StudentService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class StudentControllerTest {

	private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	void healthEndpointShouldReturnAliveMessage() throws Exception {
		StudentController controller = createController(new NoOpStudentService());

		ResponseEntity<String> response = controller.healthy();

		assertEquals(200, response.getStatusCode().value());
		assertEquals("The Service Is Alive", response.getBody());
	}

	@Test
	void getAllStudentsShouldReturnStudents() throws Exception {
		StudentDTO aman = student(1L, "Aman", "CSE");
		StudentDTO riya = student(2L, "Riya", "IT");
		StudentController controller = createController(new NoOpStudentService(List.of(aman, riya), aman, aman, aman));

		ResponseEntity<List<StudentDTO>> response = controller.getStudent();

		assertEquals(200, response.getStatusCode().value());
		assertEquals(2, response.getBody().size());
		assertEquals(1L, readLong(response.getBody().get(0), "id"));
		assertEquals("Aman", readString(response.getBody().get(0), "name"));
		assertEquals("CSE", readString(response.getBody().get(0), "branch"));
		assertEquals(2L, readLong(response.getBody().get(1), "id"));
		assertEquals("Riya", readString(response.getBody().get(1), "name"));
		assertEquals("IT", readString(response.getBody().get(1), "branch"));
	}

	@Test
	void getStudentByIdShouldReturnStudent() throws Exception {
		StudentDTO aman = student(1L, "Aman", "CSE");
		StudentController controller = createController(new NoOpStudentService(List.of(), aman, aman, aman));

		ResponseEntity<StudentDTO> response = controller.getStudentById(1L);

		assertEquals(200, response.getStatusCode().value());
		assertEquals(1L, readLong(response.getBody(), "id"));
		assertEquals("Aman", readString(response.getBody(), "name"));
		assertEquals("CSE", readString(response.getBody(), "branch"));
	}

	@Test
	void addStudentShouldCreateStudent() throws Exception {
		StudentDTO created = student(1L, "Aman", "CSE");
		StudentController controller = createController(new NoOpStudentService(List.of(), created, created, created));

		ResponseEntity<StudentDTO> response = controller.addStudent(requestBody("Aman", "CSE"));

		assertEquals(201, response.getStatusCode().value());
		assertEquals(1L, readLong(response.getBody(), "id"));
		assertEquals("Aman", readString(response.getBody(), "name"));
		assertEquals("CSE", readString(response.getBody(), "branch"));
	}

	@Test
	void updateStudentShouldUpdateStudent() throws Exception {
		StudentDTO updated = student(1L, "Aman Updated", "IT");
		StudentController controller = createController(new NoOpStudentService(List.of(), updated, updated, updated));

		ResponseEntity<StudentDTO> response = controller.updateStudent(1L, requestBody("Aman Updated", "IT"));

		assertEquals(200, response.getStatusCode().value());
		assertEquals(1L, readLong(response.getBody(), "id"));
		assertEquals("Aman Updated", readString(response.getBody(), "name"));
		assertEquals("IT", readString(response.getBody(), "branch"));
	}

	@Test
	void deleteStudentShouldReturnDeletedStudent() throws Exception {
		StudentDTO deleted = student(1L, "Aman", "CSE");
		StudentController controller = createController(new NoOpStudentService(List.of(), deleted, deleted, deleted));

		ResponseEntity<StudentDTO> response = controller.deleteStudent(1L);

		assertEquals(200, response.getStatusCode().value());
		assertEquals(1L, readLong(response.getBody(), "id"));
		assertEquals("Aman", readString(response.getBody(), "name"));
		assertEquals("CSE", readString(response.getBody(), "branch"));
	}

	@Test
	void studentRequestBodyShouldRejectBlankFields() throws Exception {
		StudentRequestBody invalid = requestBody("", "");
		Set<ConstraintViolation<StudentRequestBody>> violations = validator.validate(invalid);

		assertEquals(2, violations.size());
		assertFalse(violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("name")));
		assertFalse(violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("branch")));
	}

	@Test
	void studentDtoShouldValidateRequiredFields() throws Exception {
		StudentDTO invalid = student(0L, "", "");
		Set<ConstraintViolation<StudentDTO>> violations = validator.validate(invalid);

		assertEquals(2, violations.size());
		assertFalse(violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("name")));
		assertFalse(violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("branch")));
	}

	private StudentController createController(StudentService studentService) throws Exception {
		Constructor<StudentController> constructor = StudentController.class.getDeclaredConstructor(StudentService.class);
		constructor.setAccessible(true);
		return constructor.newInstance(studentService);
	}

	private StudentDTO student(long id, String name, String branch) throws Exception {
		StudentDTO studentDTO = new StudentDTO();
		setField(studentDTO, "id", id);
		setField(studentDTO, "name", name);
		setField(studentDTO, "branch", branch);
		return studentDTO;
	}

	private StudentRequestBody requestBody(String name, String branch) throws Exception {
		StudentRequestBody studentRequestBody = new StudentRequestBody();
		setField(studentRequestBody, "name", name);
		setField(studentRequestBody, "branch", branch);
		return studentRequestBody;
	}

	private void setField(Object target, String fieldName, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(target, value);
	}

	private long readLong(Object target, String fieldName) throws Exception {
		return (long) readField(target, fieldName);
	}

	private String readString(Object target, String fieldName) throws Exception {
		return (String) readField(target, fieldName);
	}

	private Object readField(Object target, String fieldName) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		return field.get(target);
	}

	private static final class NoOpStudentService implements StudentService {
		private final List<StudentDTO> allStudents;
		private final StudentDTO byIdStudent;
		private final StudentDTO createdStudent;
		private final StudentDTO deletedStudent;

		private NoOpStudentService() {
			this(List.of(), null, null, null);
		}

		private NoOpStudentService(List<StudentDTO> allStudents, StudentDTO byIdStudent, StudentDTO createdStudent, StudentDTO deletedStudent) {
			this.allStudents = allStudents;
			this.byIdStudent = byIdStudent;
			this.createdStudent = createdStudent;
			this.deletedStudent = deletedStudent;
		}

		@Override
		public List<StudentDTO> getAllStudents() {
			return allStudents;
		}

		@Override
		public StudentDTO getStudentById(long id) {
			return byIdStudent;
		}

		@Override
		public StudentDTO createStudent(StudentRequestBody student) {
			return createdStudent;
		}

		@Override
		public StudentDTO updateStudent(long id, StudentRequestBody student) {
			return createdStudent;
		}

		@Override
		public StudentDTO deleteStudent(long id) {
			return deletedStudent;
		}
	}
}