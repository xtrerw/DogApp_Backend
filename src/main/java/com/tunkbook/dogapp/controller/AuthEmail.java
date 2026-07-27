package com.tunkbook.dogapp.controller;

import cn.hutool.core.util.RandomUtil;
import com.tunkbook.dogapp.dto.LoginDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.MailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth/email-code")
public class AuthEmail {
    @Autowired
    private MailService mailService;

    //send code verifica
    @PostMapping("/request")
    public Result sendCode(@RequestBody LoginDto loginDto){
        try {
            mailService.sendCode(loginDto.getEmail());
            log.info("success send codigo");
            return Result.success("Código enviado. Revisa tu email.");
        } catch (BusinessException e) {
            log.info("success send codigo fail");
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
            Map<String,Object> tokenMap=mailService.verifyEmail(email,code);
            log.info("success verifica codigo");
            return Result.success(tokenMap);
        }catch (BusinessException e){
            log.error("Email code request failed, email={}", loginDto.getEmail(), e);
            return Result.error(0,e.getMessage());
        } catch (Exception e){
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
}
