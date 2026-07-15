package com.tunkbook.dogapp.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tunkbook.dogapp.constant.AuthConstant;
import com.tunkbook.dogapp.constant.RedisConstants;
import com.tunkbook.dogapp.dto.LoginDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.MailService;
import com.tunkbook.dogapp.utils.ValidatorUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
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
        // generar code pa verifica
        String code= RandomUtil.randomNumbers(6);
        // username
        String nombreUsuario = to.split("@")[0].replaceAll("[^a-zA-Z]", "");
        //contenido de email verificado
        String asunto = "Tu código de verificación de Dogo Dogo";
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
    public void verifyEmail(String email, String code) {
        //1.verificar email
        if (!ValidatorUtils.isEmail(email)){
            throw new BusinessException("EMIAL INVALIDA");
        }
        //2.obtener code verifica
        String key=LOGIN_CODE_KEY+email;
        String cacheCode=stringRedisTemplate.opsForValue().get(key);
        if (cacheCode ==null || !cacheCode.equals(code)){
            throw new BusinessException("CODIGO VERIFICADO NO ES CORRECTO");
        }
        //nuevo usuario
        User user=new User();
        //get username
        String nombreUsuario = email.split("@")[0].replaceAll("[^a-zA-Z]", "");
        //set user
        user.setName(nombreUsuario);
        user.setEmail(email);
        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setAuthProvider(AuthConstant.LOCAL);
        user.setRole(AuthConstant.USER);
        user.setLastLoginAt(OffsetDateTime.now());
        user.setCreatedAt(OffsetDateTime.now());
        user.setUpdatedAt(OffsetDateTime.now());
        //insert user
        userMapper.insert(user);
        //TODO 7.guardar info de user en redis
        //7.1 crear token
        String resetToken= UUID.randomUUID().toString(true);
        //7.2 user object a hashMap
        LoginDto loginDto= BeanUtil.copyProperties(user,LoginDto.class);
        Map<String,Object> loginDtoMap=BeanUtil.beanToMap(loginDto);
        //7.3 储存
        String tokenKey=PASSWORD_RESET_KEY+resetToken;
        stringRedisTemplate.opsForHash().putAll(tokenKey,loginDtoMap);
        //7.3 deadline de redis
        stringRedisTemplate.expire(tokenKey, PASSWORD_RESET_TTL, TimeUnit.MINUTES);
        // TODO 8.kill key de redis
        stringRedisTemplate.delete(key);
        // TODO 9.volver token pa reset password
    }
}
