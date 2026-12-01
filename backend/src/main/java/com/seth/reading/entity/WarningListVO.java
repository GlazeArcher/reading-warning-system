package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningListVO {
    private Long studentId;
    private String studentName;
    private String grade;
    private String className;

    private String profileName;
    private Double anomalyScore;
    private Integer isAnomaly;

    private String riskLevel;
    private Integer warningScore;
    private String warningReason;
    private LocalDateTime updateTime;
}