package com.tunkbook.dogapp.controller;

import com.tunkbook.dogapp.dto.RefreshTokenDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.AuthTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthTokenController {
    @Autowired
    private AuthTokenService authTokenService;

    @PostMapping("/refresh")
    public ResponseEntity<Result> refresh(@RequestBody RefreshTokenDto dto) {
        try {
            // refresh 成功时返回新的 access token 和新的 refresh token
            String refreshToken = dto == null ? null : dto.getRefreshToken();
            Map<String, Object> tokenMap = authTokenService.refreshAccessToken(refreshToken);
            return ResponseEntity.ok(Result.success(tokenMap));
        } catch (BusinessException e) {
            // refresh 失败必须返回 HTTP 401，让前端清空 token 并跳回登录
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Result.error(0, e.getMessage()));
        }
    }
}