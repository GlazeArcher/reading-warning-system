package com.seth.reading.entity;

import lombok.Data;

@Data
public class PythonTaskResult {
    private Boolean success;
    private Integer exitCode;
    private String message;
    private String output;
    private Long durationMs;
}