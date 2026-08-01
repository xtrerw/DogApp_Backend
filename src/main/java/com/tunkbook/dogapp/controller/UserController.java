package com.tunkbook.dogapp.controller;

import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.UserService;
import com.tunkbook.dogapp.utils.AuthUtils;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @DeleteMapping("/me")
    public Result deleteMe(@NotNull Authentication authentication) {
        try {
            Optional<Long> userIdOpt = AuthUtils.getUserId(authentication);
            if (userIdOpt.isEmpty()) {
                return Result.error(0, "NOT LOGIN");
            }

            userService.deleteMe(userIdOpt.get(), authentication);
            return Result.success();
        } catch (BusinessException e) {
            return Result.error(0, e.getMessage());
        } catch (Exception e) {
            return Result.error(0, "ERROR DE SERVIDOR");
        }
    }
}
