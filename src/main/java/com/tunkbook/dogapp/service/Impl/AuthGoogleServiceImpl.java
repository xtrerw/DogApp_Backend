package com.tunkbook.dogapp.service.Impl;

import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.tunkbook.dogapp.constant.AuthConstant;
import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.constant.RedisConstants;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.AuthGoogleService;
import com.tunkbook.dogapp.utils.GoogleTokenVerifier;
import com.tunkbook.dogapp.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AuthGoogleServiceImpl implements AuthGoogleService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private GoogleTokenVerifier googleTokenVerifier;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Map<String, Object> verifyIdToken(String idToken) {
        GoogleIdToken.Payload payload = googleTokenVerifier.verify(idToken);

        String googleSub = payload.getSubject();
        String email = payload.getEmail();
        boolean emailVerified = Boolean.TRUE.equals(payload.getEmailVerified());

        if (!emailVerified) {
            throw new BusinessException("Google email no es verficado");
        }
        String name = (String) payload.get("name");
        String avatarUrl = (String) payload.get("picture");

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getGoogleSub, googleSub)
        );

        if (user == null) {
            user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getEmail, email)
            );

            if (user != null) {
                user.setGoogleSub(googleSub);
                user.setEmailVerified(true);
                user.setAvatarUrl(avatarUrl);
                user.setUpdatedAt(OffsetDateTime.now());
                userMapper.updateById(user);
            }
        }

        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setGoogleSub(googleSub);
            user.setEmailVerified(emailVerified);
            user.setName(name);
            user.setAvatarUrl(avatarUrl);
            user.setAuthProvider(AuthConstant.GOOGLE);
            user.setRole(AuthConstant.USER);
            user.setEnabled(true);
            user.setCreatedAt(OffsetDateTime.now());
            user.setUpdatedAt(OffsetDateTime.now());
            userMapper.insert(user);
        }

        return createTokenMap(user);
    }

    private Map<String, Object> createTokenMap(User user) {
        //7.1 crea 3 ids,sesssion id, jti acceso token, jti refresh token, jti:以后你要让某个 token 失效、踢下线、刷新 token，就可以靠它定位。
        String sid = UUID.randomUUID().toString(true);
        String accessJti = UUID.randomUUID().toString(true);
        String refreshJti = UUID.randomUUID().toString(true);
        //7.2 info accessToken
        Map<String, Object> accessClaims = new HashMap<>();
        accessClaims.put(JwtClaimKeys.ID, user.getId());
        accessClaims.put(JwtClaimKeys.EMAIL, user.getEmail());
        accessClaims.put(JwtClaimKeys.SID, sid);
        accessClaims.put(JwtClaimKeys.JTI, accessJti);
        accessClaims.put(JwtClaimKeys.TOKEN_TYPE, JwtClaimKeys.ACCESS);
        //7.3 info refreshToken
        Map<String, Object> refreshClaims = new HashMap<>();
        refreshClaims.put(JwtClaimKeys.ID, user.getId());
        refreshClaims.put(JwtClaimKeys.EMAIL, user.getEmail());
        refreshClaims.put(JwtClaimKeys.SID, sid);
        refreshClaims.put(JwtClaimKeys.JTI, refreshJti);
        refreshClaims.put(JwtClaimKeys.TOKEN_TYPE, JwtClaimKeys.REFRESH);
        //7.4 generar String jwt
        String accessToken = JwtUtils.genAccessJwt(accessClaims);
        String refreshToken = JwtUtils.genRefreshJwt(refreshClaims);
        //7.5 access Login en redis
        Map<String, String> sessionMap = new HashMap<>();
        sessionMap.put(JwtClaimKeys.ID, String.valueOf(user.getId()));
        sessionMap.put(JwtClaimKeys.EMAIL, user.getEmail());
        sessionMap.put(JwtClaimKeys.ROLE, user.getRole());
        sessionMap.put(JwtClaimKeys.SID, sid);
        //7.6 guardar Token
        stringRedisTemplate.opsForHash().putAll(RedisConstants.AUTH_SESSION_KEY + sid, sessionMap);
        stringRedisTemplate.expire(
                RedisConstants.AUTH_SESSION_KEY + sid,
                JwtUtils.getRefreshExpiration(),
                TimeUnit.MILLISECONDS
        );

        stringRedisTemplate.opsForValue().set(
                RedisConstants.AUTH_REFRESH_KEY + refreshJti,
                sid,
                JwtUtils.getRefreshExpiration(),
                TimeUnit.MILLISECONDS
        );
        Map<String, Object> userMap = new HashMap<>();
        userMap.put(JwtClaimKeys.ID, user.getId());
        userMap.put(JwtClaimKeys.EMAIL, user.getEmail());
        userMap.put(JwtClaimKeys.NAME, user.getName());
        userMap.put(JwtClaimKeys.AVATAR, user.getAvatarUrl());
        userMap.put(JwtClaimKeys.ROLE, user.getRole());
        //7.8 volver a frontend
        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put(JwtClaimKeys.ACCESS_COOKIE, accessToken);
        tokenMap.put(JwtClaimKeys.REFRESH_COOKIE, refreshToken);
        tokenMap.put(JwtClaimKeys.TOKEN_TYPE, "Bearer");
        tokenMap.put(JwtClaimKeys.EXPIRE_TIME, JwtUtils.getAccessExpiration() / 1000);
        tokenMap.put("user", userMap);

        return tokenMap;
    }
}
