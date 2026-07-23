package com.tunkbook.dogapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tunkbook.dogapp.pojo.DogWalk;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DogWalkMapper extends BaseMapper<DogWalk> {
}
