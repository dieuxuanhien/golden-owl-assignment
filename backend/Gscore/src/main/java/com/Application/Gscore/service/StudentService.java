package com.Application.Gscore.service;

import com.Application.Gscore.domain.Student;
import com.Application.Gscore.domain.Subject;
import com.Application.Gscore.dto.Dtos.StudentScoreResponse;
import com.Application.Gscore.dto.Dtos.SubjectScore;
import com.Application.Gscore.exception.NotFoundException;
import com.Application.Gscore.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public StudentScoreResponse findScores(String registrationNumber) {
        Student student = repository.findById(registrationNumber)
                .orElseThrow(() -> new NotFoundException(
                        "No student found with registration number " + registrationNumber));
        return new StudentScoreResponse(
                student.getRegistrationNumber(),
                student.getForeignLanguageCode(),
                SubjectScore.of(student, Arrays.asList(Subject.values()))
        );
    }
}