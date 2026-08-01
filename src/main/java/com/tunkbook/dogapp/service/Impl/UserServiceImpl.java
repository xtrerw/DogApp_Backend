package com.tunkbook.dogapp.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tunkbook.dogapp.constant.JwtClaimKeys;
import com.tunkbook.dogapp.constant.RedisConstants;
import com.tunkbook.dogapp.exception.BusinessException;
import com.tunkbook.dogapp.mapper.DogMapper;
import com.tunkbook.dogapp.mapper.DogMemberMapper;
import com.tunkbook.dogapp.mapper.DogWalkMapper;
import com.tunkbook.dogapp.mapper.UserMapper;
import com.tunkbook.dogapp.pojo.DogMember;
import com.tunkbook.dogapp.pojo.DogWalk;
import com.tunkbook.dogapp.pojo.User;
import com.tunkbook.dogapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DogMapper dogMapper;

    @Autowired
    private DogMemberMapper dogMemberMapper;

    @Autowired
    private DogWalkMapper dogWalkMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional
    public void deleteMe(Long userId, Authentication authentication) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("NO EXISTE USUARIO");
        }

        List<Long> ownedDogIds = dogMemberMapper.selectList(
                new LambdaQueryWrapper<DogMember>()
                        .select(DogMember::getDogId)
                        .eq(DogMember::getUserId, userId)
                        .eq(DogMember::getRole, "OWNER")
        ).stream().map(DogMember::getDogId).toList();

        dogWalkMapper.delete(
                new LambdaQueryWrapper<DogWalk>()
                        .eq(DogWalk::getUserId, userId)
        );

        dogMemberMapper.delete(
                new LambdaQueryWrapper<DogMember>()
                        .eq(DogMember::getUserId, userId)
        );

        if (!ownedDogIds.isEmpty()) {
            dogWalkMapper.delete(
                    new LambdaQueryWrapper<DogWalk>()
                            .in(DogWalk::getDogId, ownedDogIds)
            );

            dogMemberMapper.delete(
                    new LambdaQueryWrapper<DogMember>()
                            .in(DogMember::getDogId, ownedDogIds)
            );

            dogMapper.deleteByIds(ownedDogIds);
        }

        int rows = userMapper.deleteById(userId);
        if (rows == 0) {
            throw new BusinessException("ELIMINAR USUARIO FALSO");
        }

        Object details = authentication.getDetails();
        if (details instanceof Map<?, ?> claims) {
            Object sid = claims.get(JwtClaimKeys.SID);
            if (sid instanceof String sidValue && !sidValue.isBlank()) {
                stringRedisTemplate.delete(RedisConstants.AUTH_SESSION_KEY + sidValue);
            }
        }
    }
}
