package com.Application.Gscore.domain;

import java.math.BigDecimal;

public enum ScoreLevel {
    EXCELLENT("[8;10)", BigDecimal.valueOf(8.0), BigDecimal.valueOf(10.0)),
    GOOD("[6;8)", BigDecimal.valueOf(6.0), BigDecimal.valueOf(8.0)),
    AVERAGE("[4;6)", BigDecimal.valueOf(4.0), BigDecimal.valueOf(6.0)),
    POOR("[0;4)", null, BigDecimal.valueOf(4.0));
    private final String label;
    private final BigDecimal minInclusive;
    private final BigDecimal maxExclusive;

    ScoreLevel(String label, BigDecimal minInclusive, BigDecimal maxExclusive) {
        this.label = label;
        this.minInclusive = minInclusive;
        this.maxExclusive = maxExclusive;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getMinInclusive() {
        return minInclusive;
    }

    public BigDecimal getMaxExclusive() {
        return maxExclusive;
    }

    public boolean matches(BigDecimal score) {
        boolean aboveMin = minInclusive == null || score.compareTo(minInclusive) >= 0;
        boolean belowMax = maxExclusive == null || score.compareTo(maxExclusive) < 0;
        return aboveMin && belowMax;
    }

    public static ScoreLevel valueOf(BigDecimal score) {
        for (ScoreLevel level : ScoreLevel.values()) {
            if (level.matches(score)) {
                return level;
            }
        }
        throw new IllegalArgumentException("No matching score level for score: " + score);
    }
}
