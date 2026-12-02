package com.Application.Gscore.domain;

import java.math.BigDecimal;

public enum ScoreLevel {
    EXCELLENT("[8;10]", BigDecimal.valueOf(8.0), BigDecimal.valueOf(10.0), true),
    GOOD("[6;8)", BigDecimal.valueOf(6.0), BigDecimal.valueOf(8.0), false),
    AVERAGE("[4;6)", BigDecimal.valueOf(4.0), BigDecimal.valueOf(6.0), false),
    POOR("[0;4)", null, BigDecimal.valueOf(4.0), false);
    private final String label;
    private final BigDecimal minInclusive;
    private final BigDecimal max;
    private final boolean maxInclusive;

    ScoreLevel(String label, BigDecimal minInclusive, BigDecimal max, boolean maxInclusive) {
        this.label = label;
        this.minInclusive = minInclusive;
        this.max = max;
        this.maxInclusive = maxInclusive;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getMinInclusive() {
        return minInclusive;
    }

    public BigDecimal getMax() {
        return max;
    }

    public boolean isMaxInclusive() {
        return maxInclusive;
    }

    public boolean matches(BigDecimal score) {
        boolean aboveMin = minInclusive == null || score.compareTo(minInclusive) >= 0;
        boolean belowMax = max == null
                || (maxInclusive ? score.compareTo(max) <= 0 : score.compareTo(max) < 0);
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
