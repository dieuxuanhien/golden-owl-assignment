package com.Application.Gscore.service;

import com.Application.Gscore.domain.ScoreLevel;
import com.Application.Gscore.domain.Student;
import com.Application.Gscore.domain.Subject;
import com.Application.Gscore.domain.SubjectGroup;
import com.Application.Gscore.dto.Dtos.LevelCount;
import com.Application.Gscore.dto.Dtos.SubjectLevelReportResponse;
import com.Application.Gscore.dto.Dtos.SubjectScore;
import com.Application.Gscore.dto.Dtos.TopStudentResponse;
import com.Application.Gscore.repository.ScoreReportRepository;
import com.Application.Gscore.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final ScoreReportRepository reportRepository;
    private final StudentRepository studentRepository;

    public ReportService(ScoreReportRepository reportRepository, StudentRepository studentRepository) {
        this.reportRepository = reportRepository;
        this.studentRepository = studentRepository;
    }

    public List<SubjectLevelReportResponse> levelReport() {
        List<SubjectLevelReportResponse> report = new ArrayList<>();
        long registeredTotal = studentRepository.count();
        for (Map.Entry<Subject, Map<ScoreLevel, Long>> entry : reportRepository.countByLevel().entrySet()) {
            List<LevelCount> levels = entry.getValue().entrySet().stream()
                    .map(e -> new LevelCount(e.getKey().name(), e.getKey().getLabel(), e.getValue()))
                    .toList();
            long total = levels.stream().mapToLong(LevelCount::count).sum();
            report.add(new SubjectLevelReportResponse(
                    entry.getKey().name(), entry.getKey().getDisplayName(), total, registeredTotal, levels));
        }
        return report;
    }

    public List<TopStudentResponse> TopStudentResponses(SubjectGroup group, int limit) {
        List<Student> students = reportRepository.findTop(group, limit);
        List<TopStudentResponse> result = new ArrayList<>();
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            result.add(new TopStudentResponse(i + 1, s.getRegistrationNumber(), group.totalOf(s),
                    SubjectScore.of(s, group.getSubjects())));
        }
        return result;
    }
}