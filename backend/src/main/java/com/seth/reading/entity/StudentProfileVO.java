package com.seth.reading.entity;

import lombok.Data;

@Data
public class StudentProfileVO {
    private Long studentId;
    private String studentName;
    private String grade;
    private String className;
    private Integer clusterId;
    private String profileName;
    private String profileDesc;
    private Double anomalyScore;
    private Integer isAnomaly;
}