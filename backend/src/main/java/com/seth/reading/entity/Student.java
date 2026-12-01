package com.seth.reading.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Student {
    private Long id;
    private String studentNo;
    private String name;
    private String gender;
    private String grade;
    private String className;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
