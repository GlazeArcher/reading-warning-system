package com.seth.reading.entity;

import lombok.Data;

@Data
public class WarningTrendVO {
    private String month;
    private Long count;

    public WarningTrendVO() {
    }

    public WarningTrendVO(String month, Long count) {
        this.month = month;
        this.count = count;
    }
}