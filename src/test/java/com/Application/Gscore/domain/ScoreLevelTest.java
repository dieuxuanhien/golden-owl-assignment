package com.Application.Gscore.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ScoreLevelTest {

    @ParameterizedTest
    @CsvSource({
            "10.0, EXCELLENT",
            "8.0, EXCELLENT",
            "7.99, GOOD",
            "6.0, GOOD",
            "5.99, AVERAGE",
            "4.0, AVERAGE",
            "3.99, POOR"
    })
    void classifyScoreLevel(BigDecimal score, ScoreLevel expectedLevel) {
        ScoreLevel actualLevel = ScoreLevel.valueOf(score);
        assertEquals(expectedLevel, actualLevel);
    }

}