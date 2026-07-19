package com.tunkbook.dogapp.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
    public void registrarDog(Long userId,RegisterDogDto dto) {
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
    }

    @Override
    public List<DogResponseDto> listDogs(Long userId) {
        //
        boolean isExiste=userMapper.exists(
                new LambdaQueryWrapper<User>()
                        .eq(User::getId,userId)
        );
        if (!isExiste){
            throw new BusinessException("NOT LOGIN");
        }
        List<Long> dogIds = dogMemberMapper.selectList(
                        new LambdaQueryWrapper<DogMember>()
                                .select(DogMember::getDogId)
                                .eq(DogMember::getUserId, userId)
                ).stream()
                .map(DogMember::getDogId)
                .toList();
        //get dogs
        List<Dog> dogList = dogMapper.selectByIds(dogIds);
        //dos a frontend
        List<DogResponseDto> dogs = dogList.stream()
                .map(dog -> {
                    DogResponseDto dto = new DogResponseDto();
                    BeanUtils.copyProperties(dog, dto);
                    return dto;
                })
                .toList();

        return dogs;
    }
    //dog
    @Override
    public DogResponseDto getDog(Long id) {
        Dog dog=dogMapper.selectById(id);
        DogResponseDto dto = new DogResponseDto();
        //根据dto的属性把dog里有的属性放到dto里
        BeanUtils.copyProperties(dog,dto);
        return dto;
    }
}
