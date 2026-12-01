package com.seth.reading.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class WarningRecord {
    private Long id;
    private Long studentId;
    private String riskLevel;
    private Integer warningScore;
    private String warningReason;
    private String suggestion;
    private LocalDateTime lastBorrowTime;
    private Integer overdueCount;
    private Integer maxDurationDays;
    private BigDecimal mainCategoryRatio;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}