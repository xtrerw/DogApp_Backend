package com.tunkbook.dogapp.service;

import com.tunkbook.dogapp.dto.DogResponseDto;
import com.tunkbook.dogapp.dto.RegisterDogDto;

public interface DogService {
    //add dog
    DogResponseDto registrarDog(Long userId, RegisterDogDto dto);


}
