package com.tunkbook.dogapp.service;

import com.tunkbook.dogapp.dto.LoginDto;

import java.util.Map;

public interface AuthGoogleService {
    //google token verify
    Map<String, Object> verifyIdToken(String idToken);
}
