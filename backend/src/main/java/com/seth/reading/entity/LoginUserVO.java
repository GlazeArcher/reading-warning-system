package com.seth.reading.entity;

import lombok.Data;

@Data
public class LoginUserVO {
    private Long id;
    private Long studentId;
    private String username;
    private String realName;
    private String role;
    private Integer status;
}
