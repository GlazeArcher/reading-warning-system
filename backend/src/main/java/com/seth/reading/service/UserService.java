package com.seth.reading.service;


import com.seth.reading.entity.LoginRequest;
import com.seth.reading.entity.User;
import com.seth.reading.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public User login(LoginRequest loginRequest){
        User user = userMapper.findByUsername(loginRequest.getUsername());

        if(user == null){
            return null;
        }

        if(user.getStatus() == null || user.getStatus() != 1){
            return null;
        }

        if(!user.getPassword().equals(loginRequest.getPassword())){
            return null;
        }

        user.setPassword(null);
        return user;
    }

}
