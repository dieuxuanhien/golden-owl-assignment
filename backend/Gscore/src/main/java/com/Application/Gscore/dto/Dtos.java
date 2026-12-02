package com.Application.Gscore.dto;

import com.Application.Gscore.domain.ScoreLevel;
import com.Application.Gscore.domain.Student;
import com.Application.Gscore.domain.Subject;

import java.math.BigDecimal;
import java.util.List;

public class Dtos {
    private Dtos(){}
    public record SubjectScore(String subject, String subjectName, BigDecimal score, String level){
        public static List<SubjectScore> of(Student student, List<Subject> subjects){
            return subjects.stream()
                    .filter(s-> s.scoreOf(student) != null)
                    .map(s-> {
                        BigDecimal value = s.scoreOf(student);
                        return new SubjectScore(s.name(), s.getDisplayName(), value, ScoreLevel.valueOf(value).name());
                    }).toList();
            
        }
    }

    public record StudentScoreResponse(String registrationNumber, String foreignLanguageCode,  List<SubjectScore> scores){ }


    public record LevelCount(String level, String label, Long count){}
    public record SubjectLevelReportResponse(
            String subject, String subjectName, long total, long registeredTotal, List<LevelCount> levels) {}
    public record TopStudentResponse(int rank, String registrationNumber, BigDecimal totalScore, List<SubjectScore> scores){}
    public record ApiError(int status, String message) { }
}
