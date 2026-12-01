package com.seth.reading.entity;


import lombok.Data;

@Data
public class User {
    private Long id;
    private Long studentId;
    private String username;
    private String password;
    private String realName;
    private String role;
    private Integer status;
}
