package com.Application.Gscore.controller;

import com.Application.Gscore.domain.Subject;
import com.Application.Gscore.domain.SubjectGroup;
import com.Application.Gscore.dto.Dtos;
import com.Application.Gscore.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@Validated
@Tag(name = "Score report API", description = "API for generating score reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/subject-level-report")
    @Operation(summary = "Get subject report by score level")
    public List<Dtos.SubjectLevelReportResponse> getSubjectLevelReport() {
        // Implement the logic to generate the subject level report
        return reportService.levelReport();

    }

    @GetMapping("/top-students")
    @Operation(summary = "Get top students by subject group")
    public List<Dtos.TopStudentResponse> getTopStudents(
            @RequestParam(defaultValue = "A") SubjectGroup subjectGroup,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return reportService.TopStudentResponses(subjectGroup, limit);
    }
}
