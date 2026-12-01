package com.seth.reading.entity;

import lombok.Data;

@Data
public class DashboardOverviewVO {
    private Long studentTotal;
    private Long bookTotal;
    private Long borrowTotal;
    private Long riskStudentTotal;
}