package com.tunkbook.dogapp.controller;

import com.tunkbook.dogapp.dto.LoginGoogleDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.AuthGoogleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth/google")
public class AuthGoogle {
    @Autowired
    AuthGoogleService authGoogleService;

    @PostMapping("/verify")
    public Result authGoogle(@RequestBody LoginGoogleDto googleDto){
        log.info("GOOGLE AUTH HIT, idToken present={}, length={}",
                googleDto != null && googleDto.getIdToken() != null,
                googleDto != null && googleDto.getIdToken() != null ? googleDto.getIdToken().length() : 0
        );
        try {
            Map<String, Object> tokenMap = authGoogleService.verifyIdToken(googleDto.getIdToken());
            log.info("GOOGLE AUTH......");
            return Result.success(tokenMap);
        }catch (BusinessException e){
            log.error(e.getMessage());
            return Result.error(0,e.getMessage());
        }catch (Exception e){
            log.error(e.getMessage());
            return Result.error(0,"ERROR DE SERVIDOR");
        }

    }
}
