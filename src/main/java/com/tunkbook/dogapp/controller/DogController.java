package com.tunkbook.dogapp.controller;

import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.dto.*;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import com.tunkbook.dogapp.service.DogService;
import com.tunkbook.dogapp.utils.AuthUtils;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/dogs")
public class DogController {
    @Autowired
    private DogService dogService;

    //registrar dog
    @PostMapping("/register")
    public Result registerDog(@ModelAttribute RegisterDogDto dto,@NotNull Authentication authentication){
        try {
            Optional<Long> userIdOpt=AuthUtils.getUserId(authentication);
            if (userIdOpt.isEmpty()){
                return Result.error(0,"NOT LOGIN");
            }
            //get userid
            Long userId=userIdOpt.get();

            dogService.registrarDog(userId,dto);
            return Result.success("YA AGREGA TU COMPAÑERA NUEVA ");
        } catch (BusinessException e) {
            return Result.error(0, e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
    //dogs
    @GetMapping
    public Result listDogs(@NotNull Authentication authentication){
        try{
            Optional<Long> userIdOpt=AuthUtils.getUserId(authentication);
            if (userIdOpt.isEmpty()){
                return Result.error(0,"NOT LOGIN");
            }
            //get userid
            Long userId=userIdOpt.get();
            List<DogResponseDto> dogs=dogService.listDogs(userId);
            return Result.success(dogs);
        } catch (BusinessException e){
            return Result.error(0, e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
    //detalle dog
    @GetMapping("/{id}")
    public Result Dog(@PathVariable Long id){
        try {
            //dogid
            if (id==null){
                return Result.error(0,"NO EXISTE PERRO");
            }
            DogResponseDto dog=dogService.getDog(id);
            return Result.success(dog);
        }catch (BusinessException e){
            return Result.error(0,e.getMessage());
        }catch (Exception e){
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
    //dog walk
    @PostMapping("/{dogId}/walks")
    public Result DogWalk(@PathVariable Long dogId,@NotNull Authentication authentication,@RequestBody DogWalkDto dwDto){
        try {
            //dog id
            if (dogId==null){
                return Result.error(0,"NO EXISTE PERRO");
            }
            //user id
            Optional<Long> userIdOpt=AuthUtils.getUserId(authentication);
            if (userIdOpt.isEmpty()){
                return Result.error(0,"NOT LOGIN");
            }
            //request data
            if (dwDto==null){
                return Result.error(0,"NO TIENE DATOS");
            }
            //
            if (dwDto.getStartedAt() == null || dwDto.getEndedAt() == null || !dwDto.getEndedAt().isAfter(dwDto.getStartedAt())){
                return Result.error(0,"TIEMPO INVALIDO");
            }
            //get userid
            Long userId=userIdOpt.get();
            dogService.addWalkHistory(dogId,userId,dwDto);
            return Result.success();
        } catch (BusinessException e) {
            return Result.error(0,e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
    //get dog walk diaria
    @GetMapping("/dogs/{dogId}/walks/today")
    public Result DogWalkDay(@PathVariable Long dogId,@NotNull Authentication authentication){
        try {
            //dog id
            if (dogId==null){
                return Result.error(0,"NO EXISTE PERRO");
            }
            //user id
            Optional<Long> userIdOpt=AuthUtils.getUserId(authentication);
            if (userIdOpt.isEmpty()){
                return Result.error(0,"NOT LOGIN");
            }
            //get userid
            Long userId=userIdOpt.get();
            WalkResponseTodayDto todayDto=dogService.getWalkHistoryToday(dogId,userId);
            return Result.success(todayDto);
        } catch (BusinessException e) {
            return Result.error(0,e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }
    //get dog walk mes
    @GetMapping("/dogs/{dogId}/walks/month")
    public Result DogWalkMonth(@PathVariable Long dogId,@NotNull Authentication authentication){
        try {
            //dog id
            if (dogId==null){
                return Result.error(0,"NO EXISTE PERRO");
            }
            //user id
            Optional<Long> userIdOpt=AuthUtils.getUserId(authentication);
            if (userIdOpt.isEmpty()){
                return Result.error(0,"NOT LOGIN");
            }
            //get userid
            Long userId=userIdOpt.get();
            WalkResponseMonthDto monthDto=dogService.getWalkHistoryMonth(dogId,userId);
            return Result.success(monthDto);
        } catch (BusinessException e) {
            return Result.error(0,e.getMessage());
        } catch (Exception e) {
            return Result.error(0,"ERROR DE SERVIDOR");
        }
    }

}
