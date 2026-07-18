package com.tunkbook.dogapp.service.Impl;

import com.cloudinary.Cloudinary;
import com.tunkbook.dogapp.dto.DogResponseDto;
import com.tunkbook.dogapp.dto.RegisterDogDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.DogMapper;
import com.tunkbook.dogapp.mapper.DogMemberMapper;
import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.pojo.Dog;
import com.tunkbook.dogapp.pojo.DogMember;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.DogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Service
public class DogServiceImpl implements DogService {
    @Autowired
    private DogMapper dogMapper;
    @Autowired
    private DogMemberMapper dogMemberMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private CloudinaryServiceImpl cloudinaryService;

    @Override
    public DogResponseDto registrarDog(Long userId,RegisterDogDto dto) {
        User user=userMapper.selectById(userId);
        if (user==null){
            throw new BusinessException("NO EXISTE USUARIO");
        }
        Dog newDog=new Dog();
        newDog.setName(dto.getDogName());
        newDog.setBreed(dto.getBreed());
        newDog.setDogType(dto.getDogType());
        newDog.setGender(dto.getGender());
        //推算出生日期
        if (dto.getAgeMonths() == null || dto.getAgeMonths() < 0) {
            throw new BusinessException("EDAD INVALIDA");
        }
        newDog.setEstimatedBirthDate(LocalDate.now().minusMonths(dto.getAgeMonths()));
        // Cloudinary/R2 上传链接。用cwebp文件png转webp
        String avatarUrl = cloudinaryService.uploadDogAvatar(dto.getAvatarImage());
        newDog.setAvatarUrl(avatarUrl);
        newDog.setCreatedAt(OffsetDateTime.now());
        newDog.setUpdatedAt(OffsetDateTime.now());
        int row= dogMapper.insert(newDog);
        if (row==0){
            throw new BusinessException("AGREGAR NUEVA MASCOTA FALSO");
        }
        //
        DogMember newDM=new DogMember();
        newDM.setDogId(newDog.getId());
        newDM.setUserId(user.getId());
        newDM.setRole("OWNER");
        int rowDM= dogMemberMapper.insert(newDM);
        if (rowDM==0){
            throw new BusinessException("AGREGAR NUEVA MASCOTA FALSO");
        }
        //response a frontend
        DogResponseDto response = new DogResponseDto();
        response.setId(newDog.getId());
        response.setName(newDog.getName());
        response.setBreed(newDog.getBreed());
        response.setGender(newDog.getGender());
        response.setDogType(newDog.getDogType());
        response.setAvatarUrl(newDog.getAvatarUrl());
        response.setEstimatedBirthDate(newDog.getEstimatedBirthDate());

        return response;
    }
}
