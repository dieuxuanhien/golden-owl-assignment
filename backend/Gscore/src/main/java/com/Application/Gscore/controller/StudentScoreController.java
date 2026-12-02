package com.Application.Gscore.controller;

import com.Application.Gscore.dto.Dtos;
import com.Application.Gscore.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scores")
@Validated
@Tag(name = "Student Score API", description = "API for retrieving student scores")
public class StudentScoreController {
    private final StudentService studentService;

    public StudentScoreController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/{registrationNumber}")
    @Operation(summary = "Get student score by registration number")
    public Dtos.StudentScoreResponse getScores(
            @Parameter(description = "Registration number of the student", required = true)
            @PathVariable @Pattern(regexp = "^[0-9]{8}$") String registrationNumber) {
        return studentService.findScores(registrationNumber);
    }


}
