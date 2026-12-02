package com.Application.Gscore.domain;

import java.math.BigDecimal;
import java.util.function.Function;


public enum Subject {
    MATH( "Toán", Student::getMath),
    LITERATURE( "Văn", Student::getLiterature),
    FOREIGN_LANGUAGE( "Ngoại ngữ", Student::getForeignLanguage),
    PHYSICS("Vật lý", Student::getPhysics),
    CHEMISTRY("Hóa học", Student::getChemistry),
    BIOLOGY("Sinh học", Student::getBiology),
    HISTORY("Lịch sử", Student::getHistory),
    GEOGRAPHY("Địa lý", Student::getGeography),
    CIVIC_EDUCATION("Giáo dục công dân", Student::getCivicEducation);
         // field name on Student, used to build JPQL
    private final String displayName;
    private final Function<Student, BigDecimal> extractor;

    Subject(String displayName, Function<Student, BigDecimal> extractor) {

        this.displayName = displayName;
        this.extractor = extractor;
    }



    public String getDisplayName() {
        return displayName;
    }

    public Function<Student, BigDecimal> getExtractor() {
        return extractor;
    }

    public BigDecimal scoreOf(Student student) { return extractor.apply(student); }
}

