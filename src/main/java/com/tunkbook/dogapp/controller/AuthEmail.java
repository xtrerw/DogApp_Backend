package com.tunkbook.dogapp.controller;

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
@RestController
public class AuthEmail {

    @Autowired
    private AuthService authService;
    @Autowired
    private MailService mailService;

    @PostMapping("/registrer")
    public Result registrer(@RequestBody LoginDto loginDto){
        try {
            authService.registrer(loginDto);
            return Result.success();
        } catch (BusinessException e) {
            return Result.error(0,e.getMessage());
        }catch (Exception e){
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
}
