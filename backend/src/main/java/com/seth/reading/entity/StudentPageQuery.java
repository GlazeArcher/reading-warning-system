package com.seth.reading.entity;

import lombok.Data;

@Data
public class StudentPageQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String keyword;
    private String grade;
    private String className;

    public Integer getOffset() {
        return (pageNum - 1) * pageSize;
    }
}