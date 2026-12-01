package com.seth.reading.entity;

import lombok.Data;

@Data
public class WarningOverviewVO {
    private Long highRiskCount;
    private Long midRiskCount;
    private Long lowRiskCount;
}