package com.tunkbook.dogapp.service;

import com.tunkbook.dogapp.dto.LoginDto;

public interface AuthService {
    //registro
    void registrer(LoginDto loginDto);
}
