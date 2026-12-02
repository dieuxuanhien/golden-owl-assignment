package com.Application.Gscore.repository;

import com.Application.Gscore.domain.ScoreLevel;
import com.Application.Gscore.domain.Student;
import com.Application.Gscore.domain.Subject;
import com.Application.Gscore.domain.SubjectGroup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Repository
public class ScoreReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public Map<Subject, Map<ScoreLevel, Long>> countByLevel() {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = criteriaBuilder.createTupleQuery();
        Root<Student> student = query.from(Student.class);
        List<Selection<?>> selections = new ArrayList<>();

        for (Subject subject : Subject.values()) {
            Path<BigDecimal> score = scorePath(student, subject);
            for (ScoreLevel level : ScoreLevel.values()) {
                Expression<Long> levelCount = criteriaBuilder.<Long>selectCase()
                        .when(levelPredicate(criteriaBuilder, score, level), 1L)
                        .otherwise(0L);
                selections.add(criteriaBuilder.sum(levelCount).alias(alias(subject, level)));
            }
        }

        query.multiselect(selections);
        Tuple counts = entityManager.createQuery(query).getSingleResult();
        Map<Subject, Map<ScoreLevel, Long>> result = new EnumMap<>(Subject.class);

        for (Subject subject : Subject.values()) {
            Map<ScoreLevel, Long> countsByLevel = new EnumMap<>(ScoreLevel.class);
            for (ScoreLevel level : ScoreLevel.values()) {
                Long count = counts.get(alias(subject, level), Long.class);
                countsByLevel.put(level, count == null ? 0L : count);
            }
            result.put(subject, countsByLevel);
        }

        return result;
    }

    public List<Student> findTop(SubjectGroup group, int limit) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Student> query = criteriaBuilder.createQuery(Student.class);
        Root<Student> student = query.from(Student.class);

        List<Path<BigDecimal>> scores = group.getSubjects().stream()
                .map(subject -> scorePath(student, subject))
                .toList();
        Predicate allScoresPresent = criteriaBuilder.and(scores.stream()
                .map(criteriaBuilder::isNotNull)
                .toArray(Predicate[]::new));

        Expression<BigDecimal> totalScore = scores.getFirst();
        for (int i = 1; i < scores.size(); i++) {
            totalScore = criteriaBuilder.sum(totalScore, scores.get(i));
        }

        query.select(student)
                .where(allScoresPresent)
                .orderBy(
                        criteriaBuilder.desc(totalScore),
                        criteriaBuilder.asc(student.get("registrationNumber"))
                );

        return entityManager.createQuery(query)
                .setMaxResults(limit)
                .getResultList();
    }

    private Path<BigDecimal> scorePath(Root<Student> student, Subject subject) {
        return switch (subject) {
            case MATH -> student.get("math");
            case LITERATURE -> student.get("literature");
            case FOREIGN_LANGUAGE -> student.get("foreignLanguage");
            case PHYSICS -> student.get("physics");
            case CHEMISTRY -> student.get("chemistry");
            case BIOLOGY -> student.get("biology");
            case HISTORY -> student.get("history");
            case GEOGRAPHY -> student.get("geography");
            case CIVIC_EDUCATION -> student.get("civicEducation");
        };
    }

    private Predicate levelPredicate(
            CriteriaBuilder criteriaBuilder,
            Path<BigDecimal> score,
            ScoreLevel level
    ) {
        List<Predicate> bounds = new ArrayList<>(2);

        if (level.getMinInclusive() != null) {
            bounds.add(criteriaBuilder.greaterThanOrEqualTo(score, level.getMinInclusive()));
        }
        if (level.getMax() != null) {
            if (level.isMaxInclusive()) {
                bounds.add(criteriaBuilder.lessThanOrEqualTo(score, level.getMax()));
            } else {
                bounds.add(criteriaBuilder.lessThan(score, level.getMax()));
            }
        }

        return criteriaBuilder.and(bounds.toArray(Predicate[]::new));
    }

    private String alias(Subject subject, ScoreLevel level) {
        return subject.name() + "_" + level.name();
    }
}