package com.tunkbook.dogapp.service;

import java.util.Map;

public interface AuthTokenService {
    Map<String, Object> refreshAccessToken(String refreshToken);
}