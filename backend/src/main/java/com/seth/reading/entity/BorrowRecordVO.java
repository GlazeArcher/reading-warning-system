package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BorrowRecordVO {
    private Long id;
    private String recordNo;
    private Long studentId;
    private String studentName;
    private Long bookId;
    private String bookName;
    private String category;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private Integer durationDays;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}