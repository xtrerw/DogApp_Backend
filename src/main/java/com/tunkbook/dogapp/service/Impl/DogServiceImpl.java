package com.tunkbook.dogapp.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudinary.Cloudinary;
import com.tunkbook.dogapp.dto.DogResponseDto;
import com.tunkbook.dogapp.dto.DogWalkDto;
import com.tunkbook.dogapp.dto.RegisterDogDto;
import com.tunkbook.dogapp.dto.WalkResponseTodayDto;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.DogMapper;
import com.tunkbook.dogapp.mapper.DogMemberMapper;
import com.tunkbook.dogapp.mapper.DogWalkMapper;
import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.pojo.Dog;
import com.tunkbook.dogapp.pojo.DogMember;
import com.tunkbook.dogapp.pojo.DogWalk;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.DogService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.*;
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
    private DogWalkMapper dogWalkMapper;
    @Autowired
    private CloudinaryServiceImpl cloudinaryService;
    //registrar dog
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
    //list dogs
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
    //get info dog
    @Override
    public DogResponseDto getDog(Long id) {
        Dog dog=dogMapper.selectById(id);
        DogResponseDto dto = new DogResponseDto();
        //根据dto的属性把dog里有的属性放到dto里
        BeanUtils.copyProperties(dog,dto);
        return dto;
    }

    //post dog walk
    @Override
    public void addWalkHistory(Long dogId, Long userId, DogWalkDto dwDto) {
        Boolean isExisteDog=dogMapper.exists(
                new LambdaQueryWrapper<Dog>()
                        .eq(Dog::getId,dogId)
        );
        if (!isExisteDog){
            throw new BusinessException("NO EXISTE PERRO");
        }
        Boolean isExisteUser=userMapper.exists(
                new LambdaQueryWrapper<User>()
                        .eq(User::getId,userId)
        );
        if (!isExisteUser){
            throw new BusinessException("NO EXISTE USUARIO");
        }
        //
        DogWalk newdg=new DogWalk();
        newdg.setDogId(dogId);
        newdg.setUserId(userId);
        newdg.setDistanceMeters(dwDto.getDistanceMeters());
        newdg.setStartedAt(dwDto.getStartedAt());
        newdg.setEndedAt(dwDto.getEndedAt());
        //
        long durationSeconds = Duration.between(dwDto.getStartedAt(), dwDto.getEndedAt()).getSeconds();
        newdg.setDurationSeconds(Math.toIntExact(durationSeconds));
        newdg.setCreatedAt(OffsetDateTime.now());
        //insert history walk
        dogWalkMapper.insert(newdg);
    }

    //get history de walk hoy
    @Override
    public WalkResponseTodayDto getWalkHistoryToday(Long dogId, Long userId) {
        //保持在西班牙
        ZoneId zoneId = ZoneId.of("Europe/Madrid");

        OffsetDateTime todayStart = LocalDate.now(zoneId)
                .atStartOfDay(zoneId)
                .toOffsetDateTime();

        OffsetDateTime tomorrowStart = todayStart.plusDays(1);

        List<DogWalk> walks = dogWalkMapper.selectList(
                new LambdaQueryWrapper<DogWalk>()
                        .eq(DogWalk::getDogId, dogId)
                        .eq(DogWalk::getUserId, userId)
                        .ge(DogWalk::getStartedAt, todayStart)
                        .lt(DogWalk::getStartedAt, tomorrowStart)
        );

        int totalDistanceMeters = walks.stream()
                .mapToInt(w -> w.getDistanceMeters() == null ? 0 : w.getDistanceMeters())
                .sum();

        int totalDurationSeconds = walks.stream()
                .mapToInt(w -> w.getDurationSeconds() == null ? 0 : w.getDurationSeconds())
                .sum();

        double avgSpeed = totalDurationSeconds == 0
                ? 0.0
                : totalDistanceMeters * 3.6 / totalDurationSeconds;

        WalkResponseTodayDto todayDto = new WalkResponseTodayDto();
        todayDto.setTotalDistanceMeters(totalDistanceMeters);
        todayDto.setTotalDurationSeconds(totalDurationSeconds);
        todayDto.setAvgSpeed(avgSpeed);

        return todayDto;
    }
}
