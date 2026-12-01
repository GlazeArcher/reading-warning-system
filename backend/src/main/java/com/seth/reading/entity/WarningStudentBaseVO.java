package com.seth.reading.entity;

import lombok.Data;

@Data
public class WarningStudentBaseVO {
    private Long studentId;
    private String studentName;
    private String grade;
    private String className;
}