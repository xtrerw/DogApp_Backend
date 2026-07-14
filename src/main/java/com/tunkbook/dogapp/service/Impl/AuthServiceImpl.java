package com.tunkbook.dogapp.service.Impl;

import com.tunkbook.dogapp.constant.AuthConstant;
import com.tunkbook.dogapp.dto.LoginDto;
import com.tunkbook.dogapp.mapper.AuthMapper;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    AuthMapper authMapper;
    @Autowired
    PasswordEncoder passwordEncoder;
    //registro
    @Override
    public void registrer(LoginDto loginDto) {
        //todo 存入redis ttl
        //todo 验证email
        //todo 验证通过
        User newUser=new User();
        newUser.setEmail(loginDto.getEmail());
        newUser.setPasswordHash(passwordEncoder.encode(loginDto.getPassword()));
        newUser.setAuthProvider(AuthConstant.LOCAL);
        newUser.setRole(AuthConstant.USER);
        newUser.setCreatedAt(OffsetDateTime.now());
        newUser.setUpdatedAt(OffsetDateTime.now());
        authMapper.insert(newUser);
    }
    //login

}
