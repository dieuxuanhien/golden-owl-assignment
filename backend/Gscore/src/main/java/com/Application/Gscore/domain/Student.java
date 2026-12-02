package com.Application.Gscore.domain;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Entity
@Immutable
@Table(name = "students")
public class Student {
    @Id
    @Column(length =8, nullable = false)
    private String registrationNumber;
    @Column(precision = 4, scale = 2) private BigDecimal math;
    @Column(precision = 4, scale = 2) private BigDecimal literature;
    @Column(precision = 4, scale = 2) private BigDecimal foreignLanguage;
    @Column(precision = 4, scale = 2) private BigDecimal physics;
    @Column(precision = 4, scale = 2) private BigDecimal chemistry;
    @Column(precision = 4, scale = 2) private BigDecimal biology;
    @Column(precision = 4, scale = 2) private BigDecimal history;
    @Column(precision = 4, scale = 2) private BigDecimal geography;
    @Column(precision = 4, scale = 2) private BigDecimal civicEducation;
    @Column(length = 2) private String foreignLanguageCode;
    protected Student() { }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public BigDecimal getMath() {
        return math;
    }

    public void setMath(BigDecimal math) {
        this.math = math;
    }

    public BigDecimal getLiterature() {
        return literature;
    }

    public void setLiterature(BigDecimal literature) {
        this.literature = literature;
    }

    public BigDecimal getForeignLanguage() {
        return foreignLanguage;
    }

    public void setForeignLanguage(BigDecimal foreignLanguage) {
        this.foreignLanguage = foreignLanguage;
    }

    public BigDecimal getPhysics() {
        return physics;
    }

    public void setPhysics(BigDecimal physics) {
        this.physics = physics;
    }

    public BigDecimal getChemistry() {
        return chemistry;
    }

    public void setChemistry(BigDecimal chemistry) {
        this.chemistry = chemistry;
    }

    public BigDecimal getBiology() {
        return biology;
    }

    public void setBiology(BigDecimal biology) {
        this.biology = biology;
    }

    public BigDecimal getHistory() {
        return history;
    }

    public void setHistory(BigDecimal history) {
        this.history = history;
    }

    public BigDecimal getGeography() {
        return geography;
    }

    public void setGeography(BigDecimal geography) {
        this.geography = geography;
    }

    public BigDecimal getCivicEducation() {
        return civicEducation;
    }

    public void setCivicEducation(BigDecimal civicEducation) {
        this.civicEducation = civicEducation;
    }

    public String getForeignLanguageCode() {
        return foreignLanguageCode;
    }

    public void setForeignLanguageCode(String foreignLanguageCode) {
        this.foreignLanguageCode = foreignLanguageCode;
    }
}
