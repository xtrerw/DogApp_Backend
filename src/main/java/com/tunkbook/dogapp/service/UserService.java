package com.tunkbook.dogapp.service;

import org.springframework.security.core.Authentication;

public interface UserService {
    void deleteMe(Long userId, Authentication authentication);
}
