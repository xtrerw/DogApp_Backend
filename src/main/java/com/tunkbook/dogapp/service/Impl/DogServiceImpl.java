package com.tunkbook.dogapp.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cloudinary.Cloudinary;
import com.cloudinary.EagerTransformation;
import com.tunkbook.dogapp.dto.*;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.*;
import com.tunkbook.dogapp.pojo.*;
import com.tunkbook.dogapp.service.DogService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.*;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
    private RankMapper rankMapper;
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

    //update dog
    @Override
    public DogResponseDto updateDog(Long userId, Long dogId, DogUpdateDto dto, MultipartFile avatarImage) {
        Dog dog = dogMapper.selectById(dogId);
        if (dog == null) {
            throw new BusinessException("NO EXISTE PERRO");
        }

        boolean hasAccess = dogMemberMapper.exists(
                new LambdaQueryWrapper<DogMember>()
                        .eq(DogMember::getDogId, dogId)
                        .eq(DogMember::getUserId, userId)
        );

        if (!hasAccess) {
            throw new BusinessException("NO TIENES PERMISO PARA ESTE PERRO");
        }

        if (dto != null && dto.getDogName() != null && !dto.getDogName().isBlank()) {
            dog.setName(dto.getDogName().trim());
        }

        if (avatarImage != null && !avatarImage.isEmpty()) {
            String avatarUrl = cloudinaryService.uploadDogAvatar(avatarImage);
            dog.setAvatarUrl(avatarUrl);
        }

        dog.setUpdatedAt(OffsetDateTime.now());

        int rows = dogMapper.updateById(dog);
        if (rows == 0) {
            throw new BusinessException("ACTUALIZAR PERRO FALSO");
        }

        DogResponseDto responseDto = new DogResponseDto();
        BeanUtils.copyProperties(dog, responseDto);

        return responseDto;
    }
    //delete dog
    @Override
    public void deleteDog(Long userId, Long dogId) {
        Dog dog = dogMapper.selectById(dogId);
        if (dog == null) {
            throw new BusinessException("NO EXISTE PERRO");
        }

        DogMember dogMember = dogMemberMapper.selectOne(
                new LambdaQueryWrapper<DogMember>()
                        .eq(DogMember::getDogId, dogId)
                        .eq(DogMember::getUserId, userId)
                        .last("LIMIT 1")
        );

        if (dogMember == null) {
            throw new BusinessException("NO TIENES PERMISO PARA ESTE PERRO");
        }

        if (!"OWNER".equals(dogMember.getRole())) {
            throw new BusinessException("SOLO EL OWNER PUEDE ELIMINAR ESTE PERRO");
        }

        dogWalkMapper.delete(
                new LambdaQueryWrapper<DogWalk>()
                        .eq(DogWalk::getDogId, dogId)
        );

        dogMemberMapper.delete(
                new LambdaQueryWrapper<DogMember>()
                        .eq(DogMember::getDogId, dogId)
        );

        int rows = dogMapper.deleteById(dogId);
        if (rows == 0) {
            throw new BusinessException("ELIMINAR PERRO FALSO");
        }
    }

    //post dog walk
    @Override
    public void addWalkHistory(Long dogId, Long userId, DogWalkDto dwDto) {
        //dog exsite
        boolean isExisteDog=dogMapper.exists(
                new LambdaQueryWrapper<Dog>()
                        .eq(Dog::getId,dogId)
        );
        if (!isExisteDog){
            throw new BusinessException("NO EXISTE PERRO");
        }
        //user existe
        boolean isExisteUser=userMapper.exists(
                new LambdaQueryWrapper<User>()
                        .eq(User::getId,userId)
        );
        if (!isExisteUser){
            throw new BusinessException("NO EXISTE USUARIO");
        }
        //dog 属于 user
        boolean hasAccess = dogMemberMapper.exists(
                new LambdaQueryWrapper<DogMember>()
                        .eq(DogMember::getDogId, dogId)
                        .eq(DogMember::getUserId, userId)
        );

        if (!hasAccess) {
            throw new BusinessException("NO TIENES PERMISO PARA ESTE PERRO");
        }
        //
        DogWalk newdg=new DogWalk();
        newdg.setDogId(dogId);
        newdg.setUserId(userId);
        newdg.setDistanceMeters(dwDto.getDistanceMeters());
        newdg.setStartedAt(dwDto.getStartedAt());
        newdg.setEndedAt(dwDto.getEndedAt());
        //
        if (dwDto.getTrackLine() == null || dwDto.getTrackLine().isEmpty()) {
            throw new BusinessException("NO EXISTE RUTA");
        }
        String trackLineGeoJson = toLineStringGeoJson(dwDto.getTrackLine());
        newdg.setTrackLine(trackLineGeoJson);
        //
        long durationSeconds = Duration.between(dwDto.getStartedAt(), dwDto.getEndedAt()).getSeconds();
        newdg.setDurationSeconds(Math.toIntExact(durationSeconds));
        newdg.setCreatedAt(OffsetDateTime.now());
        //insert history walk
        dogWalkMapper.insertWithTrackLine(newdg);
    }

    //GIS类型转换
    private String toLineStringGeoJson(List<TrackPointDto> points) {
        if (points == null || points.size() < 2) {
            throw new BusinessException("RUTA INVALIDA");
        }

        String coordinates = points.stream()
                .map(point -> {
                    if (point.getLongitude() == null || point.getLatitude() == null) {
                        throw new BusinessException("PUNTO DE RUTA INVALIDO");
                    }

                    return "[" + point.getLongitude() + "," + point.getLatitude() + "]";
                })
                .collect(Collectors.joining(","));

        return "{\"type\":\"LineString\",\"coordinates\":[" + coordinates + "]}";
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
        //walk route today
        List<WalkRouteDto> walkRoutes = dogWalkMapper.selectTodayWalkRoutes(
                dogId,
                userId,
                todayStart,
                tomorrowStart
        );
        todayDto.setWalks(walkRoutes);
        return todayDto;
    }

    @Override
    public WalkResponseMonthDto getWalkHistoryMonth(Long dogId, Long userId) {
        // 使用西班牙时区计算“本月”，避免服务器部署到其他时区后日期统计出错
        ZoneId zoneId = ZoneId.of("Europe/Madrid");
        // 当前年月，例如 2026-07
        YearMonth yearMonth = YearMonth.now(zoneId);
        // 本月开始时间：本月 1 号 00:00:00
        OffsetDateTime monthStart = yearMonth
                .atDay(1)
                .atStartOfDay(zoneId)
                .toOffsetDateTime();
        // 下个月开始时间，用作查询上边界
        OffsetDateTime nextMonthStart = yearMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay(zoneId)
                .toOffsetDateTime();
        // 查询当前用户给这只狗在本月创建的所有遛狗记录
        List<DogWalk> walks = dogWalkMapper.selectList(
                new LambdaQueryWrapper<DogWalk>()
                        .eq(DogWalk::getDogId, dogId)
                        .eq(DogWalk::getUserId, userId)
                        .ge(DogWalk::getStartedAt, monthStart)
                        .lt(DogWalk::getStartedAt, nextMonthStart)
        );
        // 统计本月总距离，null 按 0 处理，避免空值导致计算异常
        int totalDistanceMeters = walks.stream()
                .mapToInt(w -> w.getDistanceMeters() == null ? 0 : w.getDistanceMeters())
                .sum();
        // 根据本月总距离匹配当前段位规则
        Rank rankNow = rankMapper.selectOne(
                new LambdaQueryWrapper<Rank>()
                        .le(Rank::getMinDistanceMeters, totalDistanceMeters)
                        .and(wrapper -> wrapper
                                .gt(Rank::getMaxDistanceMeters, totalDistanceMeters)
                                .or()
                                .isNull(Rank::getMaxDistanceMeters)
                        )
                        .orderByAsc(Rank::getSortOrder)
                        .last("LIMIT 1")
        );
        // 如果数据库没有匹配到段位，默认返回 BRONZE
        String rank = rankNow == null ? "BRONZE" : rankNow.getRankCode();

        int percent = 0;
        if (rankNow != null) {
            if (rankNow.getMaxDistanceMeters() == null) {
                // 最高段位没有上限，直接显示 100%
                percent = 100;
            } else {
                // 计算当前段位内的进度，例如 SILVER 10000-30000，当前 20000 => 50%
                int min = rankNow.getMinDistanceMeters();
                int max = rankNow.getMaxDistanceMeters();
                percent = (totalDistanceMeters - min) * 100 / (max - min);

                // 防止异常规则或边界数据让 percent 超出 0-100
                percent = Math.max(0, Math.min(100, percent));
            }
        }
        WalkResponseMonthDto monthDto = new WalkResponseMonthDto();
        // 返回西班牙语月份名，例如 julio
        monthDto.setMonth(yearMonth.toString());
        monthDto.setMonthName(
                yearMonth.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES"))
        );
        monthDto.setTotalDistanceMeters(totalDistanceMeters);
        monthDto.setRank(rank);
        monthDto.setRankImg(rankNow == null ? null : rankNow.getRankImgUrl());
        monthDto.setPercent(percent);

        return monthDto;
    }
}
