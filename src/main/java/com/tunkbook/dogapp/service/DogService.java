package com.tunkbook.dogapp.service;

import com.tunkbook.dogapp.dto.DogResponseDto;
import com.tunkbook.dogapp.dto.DogWalkDto;
import com.tunkbook.dogapp.dto.RegisterDogDto;
import com.tunkbook.dogapp.dto.WalkResponseTodayDto;

import java.util.List;

public interface DogService {
    //add dog
    void registrarDog(Long userId, RegisterDogDto dto);
    //dog list
    List<DogResponseDto> listDogs(Long userId);
    //dog
    DogResponseDto getDog(Long id);
    //add historia de paseo
    void addWalkHistory(Long dogId, Long userId, DogWalkDto dwDto);
    //get historia de hoy
    WalkResponseTodayDto getWalkHistoryToday(Long dogId, Long userId);
}
