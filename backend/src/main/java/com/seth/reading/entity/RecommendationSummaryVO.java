package com.seth.reading.entity;

import lombok.Data;

import java.util.List;

@Data
public class RecommendationSummaryVO {
    private Long studentId;
    private String studentName;
    private String grade;
    private String className;
    private String riskLevel;
    private List<String> preferredCategories;
}