package com.tunkbook.dogapp.service;

import com.tunkbook.dogapp.dto.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DogService {
    //add dog
    void registrarDog(Long userId, RegisterDogDto dto);
    //dog list
    List<DogResponseDto> listDogs(Long userId);
    //dog
    DogResponseDto getDog(Long id);
    //update dog
    DogResponseDto updateDog(Long userId, Long dogId, DogUpdateDto dto, MultipartFile avatarImage);
    //delete dog
    void deleteDog(Long aLong, Long id);


    //add historia de paseo
    void addWalkHistory(Long dogId, Long userId, DogWalkDto dwDto);
    //get historia de hoy
    WalkResponseTodayDto getWalkHistoryToday(Long dogId, Long userId);
    //get historia de month
    WalkResponseMonthDto getWalkHistoryMonth(Long dogId, Long userId);

}
