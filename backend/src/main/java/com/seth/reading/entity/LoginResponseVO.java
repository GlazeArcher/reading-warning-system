package com.seth.reading.entity;

import lombok.Data;

@Data
public class LoginResponseVO {
    private String token;
    private LoginUserVO user;
}