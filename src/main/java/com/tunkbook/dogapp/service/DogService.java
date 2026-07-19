package com.tunkbook.dogapp.service;

import com.tunkbook.dogapp.dto.DogResponseDto;
import com.tunkbook.dogapp.dto.RegisterDogDto;

import java.util.List;

public interface DogService {
    //add dog
    void registrarDog(Long userId, RegisterDogDto dto);
    //dog list
    List<DogResponseDto> listDogs(Long userId);
    //dog
    DogResponseDto getDog(Long id);
}
