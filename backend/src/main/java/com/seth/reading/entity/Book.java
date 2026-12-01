package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Book {
    private Long id;
    private String coverUrl;
    private String bookNo;
    private String bookName;
    private String category;
    private String author;
    private String publisher;
    private String keywords;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
