package com.seth.reading.entity;

import lombok.Data;

@Data
public class BorrowTrendVO {
    private String month;
    private Long count;

    public BorrowTrendVO() {
    }

    public BorrowTrendVO(String month, Long count) {
        this.month = month;
        this.count = count;
    }
}