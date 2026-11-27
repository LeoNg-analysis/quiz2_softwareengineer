package com.example.crs.controller;

import com.example.crs.model.Student;
import com.example.crs.model.StudentLoginRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@CrossOrigin(origins = "http://localhost:5173") // Stay consistent with CourseController for Vue
@RestController
@RequestMapping("/api")
public class StudentController {

    // Task 1: Simulate "in-memory" Student "Database"
    private static final Map<String, Student> studentDatabase = new ConcurrentHashMap<>();

    // generate a test account
    static {
        Student defaultStudent = new Student();
        defaultStudent.setStudentId("1001");
        defaultStudent.setPassword("123456");
        defaultStudent.setName("Test Student");
        defaultStudent.setEmail("test@school.edu");
        studentDatabase.put("1001", defaultStudent);
    }

    // ===== Task 2: REGISTER =====
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student newStudent) {

        // 0. ID or password empty -> 400
        if (newStudent.getStudentId() == null || newStudent.getStudentId().trim().isEmpty()
                || newStudent.getPassword() == null || newStudent.getPassword().trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Student ID and Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }

        // 1. ID already exists -> 409
        if (studentDatabase.containsKey(newStudent.getStudentId())) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Registration failed: Student ID already exists.");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        // 2. New ID -> save into the map
        studentDatabase.put(newStudent.getStudentId(), newStudent);

        // 3. Success -> 201
        Map<String, String> ok = new HashMap<>();
        ok.put("message", "Registration successful!");
        return ResponseEntity.status(HttpStatus.CREATED).body(ok);
    }

    // ===== Task 3: LOGIN (checks the map) =====
 // ===== Quiz 2: Role-Based Login =====
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody StudentLoginRequest loginRequest) {

        String userId = loginRequest.getUserId();
        String password = loginRequest.getPassword();
        String role = loginRequest.getRole();

        Map<String, Object> response = new HashMap<>();

        // 0. Validate empty fields
        if (userId == null || userId.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {

            response.put("status", "error");
            response.put("message", "User ID and Password cannot be empty.");

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        // 1. Faculty Login
        if ("FACULTY".equals(role)) {

            if ("faculty1".equals(userId) && "123".equals(password)) {

                response.put("status", "success");
                response.put("userId", userId);
                response.put("role", "FACULTY");

                return ResponseEntity.ok(response);

            } else {

                response.put("status", "error");
                response.put("message", "Invalid Faculty credentials.");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }
        }

        // 2. Student Login
        if ("STUDENT".equals(role)) {

            Student student = studentDatabase.get(userId);

            if (student != null && student.getPassword().equals(password)) {

                response.put("status", "success");
                response.put("userId", student.getStudentId());
                response.put("id", student.getStudentId());
                response.put("name", student.getName());
                response.put("role", "STUDENT");

                return ResponseEntity.ok(response);

            } else {

                response.put("status", "error");
                response.put("message", "Invalid Student ID or Password.");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }
        }

        // 3. Invalid Role
        response.put("status", "error");
        response.put("message", "Invalid user role.");

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}