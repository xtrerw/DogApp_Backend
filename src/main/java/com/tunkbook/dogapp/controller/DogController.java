package com.tunkbook.dogapp.controller;

import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.dto.DogResponseDto;
import com.tunkbook.dogapp.dto.RegisterDogDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.DogService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dogs")
public class DogController {
    @Autowired
    private DogService dogService;

    //registrar dog
    @PostMapping("/register")
    public Result registerDog(@ModelAttribute RegisterDogDto dto,@NotNull Authentication authentication){
        try {
            Object details = authentication.getDetails();

            if (!(details instanceof Map<?, ?> claims)) {
                return Result.error(0, "NOT LOGIN");
            }

            Object idValue = claims.get(JwtClaimKeys.ID);
            if (!(idValue instanceof Number)) {
                return Result.error(0, "NOT LOGIN");
            }

            Long userId = ((Number) idValue).longValue();

            dogService.registrarDog(userId,dto);
            return Result.success("YA AGREGA TU COMPAÑERA NUEVA ");
        } catch (BusinessException e) {
            return Result.error(0, e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }

    @GetMapping
    public Result listDogs(@NotNull Authentication authentication){
        try{
            Object details = authentication.getDetails();

            if (!(details instanceof Map<?, ?> claims)) {
                return Result.error(0, "NOT LOGIN");
            }

            Object idValue = claims.get(JwtClaimKeys.ID);
            if (!(idValue instanceof Number)) {
                return Result.error(0, "NOT LOGIN");
            }

            Long userId = ((Number) idValue).longValue();

            List<DogResponseDto> dogs= dogService.listDogs(userId);

            return Result.success(dogs);
        } catch (BusinessException e){
            return Result.error(0, e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
}
