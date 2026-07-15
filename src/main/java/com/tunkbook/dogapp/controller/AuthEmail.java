package com.tunkbook.dogapp.controller;

import cn.hutool.core.util.RandomUtil;
import com.tunkbook.dogapp.dto.LoginDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.AuthService;
import com.tunkbook.dogapp.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController("/auth/email-code")
public class AuthEmail {

    @Autowired
    private AuthService authService;
    @Autowired
    private MailService mailService;

    //send code verifica
    @PostMapping("/request")
    public Result sendCode(@RequestBody String email){
        try {
            // generar code pa verifica
            String code= RandomUtil.randomNumbers(6);
            mailService.sendCode(email,code);
            return Result.success("Código enviado. Revisa tu email.");
        } catch (BusinessException e) {
            return Result.error(0,e.getMessage());
        }catch (Exception e){
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
    //verifica code
    @PostMapping("/verify")
    public Result verifyCode(@RequestBody LoginDto loginDto){
        try {
            String email=loginDto.getEmail();
            String code= loginDto.getCode();
            //todo verificar code
            return Result.success();
        }catch (BusinessException e){
            return Result.error(0,e.getMessage());
        } catch (Exception e){
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
}
