package com.Application.Gscore.domain;

import java.math.BigDecimal;
import java.util.List;

public enum SubjectGroup {
    A("Group A (Toán, Vật Lý, Hóa học)", Subject.MATH, Subject.PHYSICS, Subject.CHEMISTRY),
    B("Group B (Toán, Hóa học, Sinh học)", Subject.MATH, Subject.CHEMISTRY, Subject.BIOLOGY),
    C("Group C (Ngữ Văn, Lịch Sử, Địa lý)", Subject.LITERATURE, Subject.HISTORY, Subject.GEOGRAPHY),
    D("Group D (Toán, Ngữ Văn, Ngoại ngữ)", Subject.MATH, Subject.LITERATURE, Subject.FOREIGN_LANGUAGE);

    private final String displayName;
    private final List<Subject> subjects;
    SubjectGroup(String displayName, Subject... subjects) {
        this.displayName = displayName;
        this.subjects = List.of(subjects);
    }
    public String getDisplayName() { return displayName; }
    public List<Subject> getSubjects() { return subjects; }

    public BigDecimal totalOf(Student student) {
        return subjects.stream()
                .map(s -> s.scoreOf(student))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
