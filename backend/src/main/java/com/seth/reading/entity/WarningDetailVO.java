package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningDetailVO {
    private Long studentId;
    private String studentName;
    private String grade;
    private String className;

    private String profileName;
    private String profileDesc;
    private Double anomalyScore;
    private Integer isAnomaly;

    private String riskLevel;
    private Integer warningScore;
    private String warningReason;
    private String suggestion;

    private LocalDateTime lastBorrowTime;
    private Integer overdueCount;
    private Integer maxDurationDays;
    private Double mainCategoryRatio;

    private LocalDateTime updateTime;
}