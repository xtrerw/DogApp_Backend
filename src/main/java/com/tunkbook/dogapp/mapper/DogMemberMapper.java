package com.tunkbook.dogapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tunkbook.dogapp.pojo.DogMember;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DogMemberMapper extends BaseMapper<DogMember> {
}
