package com.seth.reading.entity;

import lombok.Data;

@Data
public class ClassBorrowStatVO {
    private String className;
    private Long borrowCount;
}