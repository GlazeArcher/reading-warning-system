package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecommendationVO {
    private Long studentId;
    private Long bookId;
    private String coverUrl;
    private String bookNo;
    private String bookName;
    private String category;
    private String author;
    private String publisher;
    private String keywords;
    private String description;
    private Integer score;
    private String recType;
    private String recReason;
    private LocalDateTime createTime;
}