package com.tunkbook.dogapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tunkbook.dogapp.pojo.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuthMapper extends BaseMapper<User> {
}
