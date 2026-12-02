package com.Application.Gscore.service;

import com.Application.Gscore.domain.ScoreLevel;
import com.Application.Gscore.domain.Subject;
import com.Application.Gscore.dto.Dtos.SubjectLevelReportResponse;
import com.Application.Gscore.repository.ScoreReportRepository;
import com.Application.Gscore.repository.StudentRepository;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportServiceTest {

    @Test
    void levelReportIncludesRegisteredStudentsSeparatelyFromStudentsWithScores() {
        ScoreReportRepository reportRepository = mock(ScoreReportRepository.class);
        StudentRepository studentRepository = mock(StudentRepository.class);
        Map<ScoreLevel, Long> counts = new EnumMap<>(ScoreLevel.class);
        counts.put(ScoreLevel.EXCELLENT, 10L);
        counts.put(ScoreLevel.GOOD, 20L);
        counts.put(ScoreLevel.AVERAGE, 30L);
        counts.put(ScoreLevel.POOR, 25L);

        when(reportRepository.countByLevel()).thenReturn(Map.of(Subject.MATH, counts));
        when(studentRepository.count()).thenReturn(100L);

        List<SubjectLevelReportResponse> reports =
                new ReportService(reportRepository, studentRepository).levelReport();

        assertEquals(1, reports.size());
        assertEquals(85L, reports.getFirst().total());
        assertEquals(100L, reports.getFirst().registeredTotal());
    }
}
