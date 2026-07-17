package com.tunkbook.dogapp.controller;

import com.tunkbook.dogapp.dto.RegisterDogDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.pojo.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dogs")
public class DogController {

    //registrar dog
    @PostMapping
    public Result registerDog(@RequestBody RegisterDogDto dto){
        try {

            return Result.success();
        } catch (BusinessException e) {
            return Result.error(0, e.getMessage());
        }
    }

    @GetMapping
    public Result listDogs(){
        return Result.success();
    }
}
