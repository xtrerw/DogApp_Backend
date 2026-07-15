package com.tunkbook.dogapp.service.Impl;

import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    UserMapper userMapper;
    @Autowired
    PasswordEncoder passwordEncoder;


}
