package com.seth.reading.entity;

import lombok.Data;

@Data
public class StudentRankVO {
    private Long studentId;
    private String studentName;
    private String className;
    private Long borrowCount;
}