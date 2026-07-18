package com.tunkbook.dogapp.service.Impl;

import cn.hutool.core.lang.UUID;
import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.constant.RedisConstants;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.service.AuthTokenService;
import com.tunkbook.dogapp.utils.JwtUtils;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AuthTokenServiceImpl implements AuthTokenService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Map<String, Object> refreshAccessToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException("Refresh token vacío");
        }

        Map<String, Object> claims;
        try {
            // 1. 解析 refresh token，签名错误或过期都会在这里抛异常
            claims = JwtUtils.parseJwt(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException("Refresh token inválido o expirado");
        }

        // 2. 确认这个 token 的类型真的是 refresh，不能拿 access token 来刷新
        String tokenType = (String) claims.get(JwtClaimKeys.TOKEN_TYPE);
        if (!JwtClaimKeys.REFRESH.equals(tokenType)) {
            throw new BusinessException("No es refresh token");
        }

        String sid = (String) claims.get(JwtClaimKeys.SID);
        String oldRefreshJti = (String) claims.get(JwtClaimKeys.JTI);
        String email = (String) claims.get(JwtClaimKeys.EMAIL);
        Object userId = claims.get(JwtClaimKeys.ID);

        if (sid == null || sid.isBlank() || oldRefreshJti == null || oldRefreshJti.isBlank()) {
            throw new BusinessException("Refresh token inválido");
        }

        // 3. 去 Redis 校验 refresh token 是否还在白名单里
        String oldRefreshKey = RedisConstants.AUTH_REFRESH_KEY + oldRefreshJti;
        String savedSid = stringRedisTemplate.opsForValue().get(oldRefreshKey);
        if (savedSid == null || !savedSid.equals(sid)) {
            throw new BusinessException("Refresh token expirado");
        }

        // 4. 再确认登录 session 还有效；用户退出登录或 session 过期时不能刷新
        Boolean sessionExists = stringRedisTemplate.hasKey(RedisConstants.AUTH_SESSION_KEY + sid);
        if (!Boolean.TRUE.equals(sessionExists)) {
            throw new BusinessException("Sesión expirada");
        }

        // 5. 生成新的 access token
        String newAccessJti = UUID.randomUUID().toString(true);
        Map<String, Object> accessClaims = new HashMap<>();
        if (userId != null) {
            accessClaims.put(JwtClaimKeys.ID, userId);
        }
        accessClaims.put(JwtClaimKeys.EMAIL, email);
        accessClaims.put(JwtClaimKeys.SID, sid);
        accessClaims.put(JwtClaimKeys.JTI, newAccessJti);
        accessClaims.put(JwtClaimKeys.TOKEN_TYPE, JwtClaimKeys.ACCESS);
        String newAccessToken = JwtUtils.genAccessJwt(accessClaims);

        // 6. 轮换 refresh token：删除旧 refresh，签发新 refresh
        String newRefreshJti = UUID.randomUUID().toString(true);
        Map<String, Object> refreshClaims = new HashMap<>();
        if (userId != null) {
            refreshClaims.put(JwtClaimKeys.ID, userId);
        }
        refreshClaims.put(JwtClaimKeys.EMAIL, email);
        refreshClaims.put(JwtClaimKeys.SID, sid);
        refreshClaims.put(JwtClaimKeys.JTI, newRefreshJti);
        refreshClaims.put(JwtClaimKeys.TOKEN_TYPE, JwtClaimKeys.REFRESH);
        String newRefreshToken = JwtUtils.genRefreshJwt(refreshClaims);

        stringRedisTemplate.delete(oldRefreshKey);
        stringRedisTemplate.opsForValue().set(
                RedisConstants.AUTH_REFRESH_KEY + newRefreshJti,
                sid,
                JwtUtils.getRefreshExpiration(),
                TimeUnit.MILLISECONDS
        );
        stringRedisTemplate.expire(
                RedisConstants.AUTH_SESSION_KEY + sid,
                JwtUtils.getRefreshExpiration(),
                TimeUnit.MILLISECONDS
        );

        // 7. 返回给前端，前端保存新的 access token；如果支持轮换，也保存新的 refresh token
        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put(JwtClaimKeys.ACCESS_COOKIE, newAccessToken);
        tokenMap.put(JwtClaimKeys.REFRESH_COOKIE, newRefreshToken);
        tokenMap.put(JwtClaimKeys.TOKEN_TYPE, "Bearer");
        tokenMap.put(JwtClaimKeys.EXPIRE_TIME, JwtUtils.getAccessExpiration() / 1000);

        return tokenMap;
    }
}