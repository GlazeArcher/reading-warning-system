package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BorrowRecord {
    private Long id;
    private String recordNo;
    private Long studentId;
    private Long bookId;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private Integer durationDays;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}