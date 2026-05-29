package com.jobboard.controller;

import com.jobboard.dto.request.StudentProfileRequest;
import com.jobboard.dto.response.StudentProfileResponse;
import com.jobboard.security.UserPrincipal;
import com.jobboard.service.StudentService;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student/profile")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<StudentProfileResponse> getProfile(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(studentService.getProfile(principal.getUsername()));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('ROLE_STUDENT')")
    public ResponseEntity<StudentProfileResponse> updateProfile(@Valid @RequestBody StudentProfileRequest request,
                                                                @Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(studentService.updateProfile(principal.getUsername(), request));
    }
}
