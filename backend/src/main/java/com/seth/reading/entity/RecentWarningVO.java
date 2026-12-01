package com.seth.reading.entity;

import lombok.Data;

@Data
public class RecentWarningVO {
    private String studentName;
    private String className;
    private String riskLevel;
    private String warningTime;
}