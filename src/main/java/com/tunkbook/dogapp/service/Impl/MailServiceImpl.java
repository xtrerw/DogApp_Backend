package com.tunkbook.dogapp.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tunkbook.dogapp.constant.AuthConstant;
import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.constant.RedisConstants;
import com.tunkbook.dogapp.dto.LoginDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.MailService;
import com.tunkbook.dogapp.utils.JwtUtils;
import com.tunkbook.dogapp.utils.ValidatorUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.tunkbook.dogapp.constant.RedisConstants.*;

@Service
public class MailServiceImpl implements MailService {
    @Value("${spring.mail.username}")
    private String applicationMail;
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void sendCode(String to) {
        //给google play的邮箱，不用发验证码
        if ("decohomexw@gmail.com".equals(to.trim().toLowerCase())) {
            return;
        }
        // generar code pa verifica
        String code= RandomUtil.randomNumbers(4);
        // username
        String nombreUsuario = to.split("@")[0].replaceAll("[^a-zA-Z]", "");
        //contenido de email verificado
        String asunto = "Tu código de verificación : " + code;
        String cuerpo = String.format(
                "¡Hola %s!\n\n" +
                        "Para iniciar sesión en tu cuenta de Dogo Dogo, ingresa el siguiente código de verificación:\n\n" +
                        "%s\n\n" +
                        "Por favor, no compartas este código con nadie.\n" +
                        "El equipo de Dogo Dogo nunca te pedirá este código.",
                nombreUsuario, code
        );

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(applicationMail);
        message.setTo(to);
        message.setSubject(asunto);
        message.setText(cuerpo);

        mailSender.send(message);
        // 邮件发送成功后，把验证码存到 Redis
        String key = RedisConstants.LOGIN_CODE_KEY + to.trim().toLowerCase();
        stringRedisTemplate.opsForValue().set(
                key,
                code,
                RedisConstants.LOGIN_CODE_TTL,
                TimeUnit.MINUTES
        );
    }

    //verificar email
    @Override
    public Map<String, Object> verifyEmail(String email, String code) {
        String normalizedEmail = email.trim().toLowerCase();
        //1.verificar email
        if (!ValidatorUtils.isEmail(normalizedEmail)){
            throw new BusinessException("EMIAL INVALIDA");
        }
        //给google 验证的邮箱
        boolean isGooglePlayReviewer =
                "decohomexw@gmail.com".equals(normalizedEmail)
                        && "1234".equals(code);

        String key = RedisConstants.LOGIN_CODE_KEY + normalizedEmail;

        //2.obtener code verifica
        if (!isGooglePlayReviewer) {
            String cacheCode = stringRedisTemplate.opsForValue().get(key);
            if (cacheCode == null || !cacheCode.equals(code)) {
                throw new BusinessException("CODIGO VERIFICADO NO ES CORRECTO");
            }
        }
        //verificar si hay usuario
        User user=userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getEmail,normalizedEmail)
        );
        if (user==null){
            //nuevo usuario
            User newUser=new User();
            //get username
            String nombreUsuario = email.split("@")[0].replaceAll("[^a-zA-Z]", "");
            //set user
            newUser.setName(nombreUsuario);
            newUser.setEmail(normalizedEmail);
            newUser.setEmailVerified(true);
            newUser.setEnabled(true);
            newUser.setAuthProvider(AuthConstant.LOCAL);
            newUser.setRole(AuthConstant.USER);
            newUser.setLastLoginAt(OffsetDateTime.now());
            newUser.setCreatedAt(OffsetDateTime.now());
            newUser.setUpdatedAt(OffsetDateTime.now());
            user=newUser;
            //insert user
            userMapper.insert(user);
        }
        //TODO 7.guardar info de user en redis
        //7.1 crea 3 ids,sesssion id, jti acceso token, jti refresh token, jti:以后你要让某个 token 失效、踢下线、刷新 token，就可以靠它定位。
        String sid=UUID.randomUUID().toString(true);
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
        sessionMap.put(JwtClaimKeys.SID,sid);
            //guardar en redis 7 dias
        stringRedisTemplate.opsForHash().putAll(AUTH_SESSION_KEY+sid,sessionMap);//map->redis hash
        stringRedisTemplate.expire(AUTH_SESSION_KEY+sid,JwtUtils.getRefreshExpiration(),TimeUnit.MILLISECONDS);//设置过期时间
        //7.6 guardar refresh Token
        stringRedisTemplate.opsForValue().set(
                AUTH_REFRESH_KEY+refreshJti,
                sid,
                JwtUtils.getRefreshExpiration(),
                TimeUnit.MILLISECONDS
        );
        //7.7 delete code verifica
        if (!isGooglePlayReviewer) {
            stringRedisTemplate.delete(key);
        }
        //7.8.1 userMap
        Map<String, Object> userMap = new HashMap<>();
        userMap.put(JwtClaimKeys.ID, user.getId());
        userMap.put(JwtClaimKeys.EMAIL, user.getEmail());
        userMap.put(JwtClaimKeys.NAME, user.getName());
        userMap.put(JwtClaimKeys.ROLE, user.getRole());
        //7.8.2 volver a frontend
        Map<String, Object> tokenMap = new HashMap<>();
        tokenMap.put(JwtClaimKeys.ACCESS_COOKIE, accessToken);
        tokenMap.put(JwtClaimKeys.REFRESH_COOKIE, refreshToken);
        tokenMap.put(JwtClaimKeys.TOKEN_TYPE, "Bearer");
        tokenMap.put(JwtClaimKeys.EXPIRE_TIME, JwtUtils.getAccessExpiration() / 1000);
        tokenMap.put("user", userMap);

        return tokenMap;
    }
}
