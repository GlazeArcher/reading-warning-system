package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecommendationRecord {
    private Long id;
    private Long studentId;
    private Long bookId;
    private Integer score;
    private String recType;
    private String recReason;
    private LocalDateTime createTime;
}