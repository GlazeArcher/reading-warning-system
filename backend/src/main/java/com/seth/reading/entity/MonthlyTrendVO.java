package com.seth.reading.entity;

import lombok.Data;

@Data
public class MonthlyTrendVO {
    private String month;
    private Long count;

    public MonthlyTrendVO() {
    }

    public MonthlyTrendVO(String month, Long count) {
        this.month = month;
        this.count = count;
    }
}