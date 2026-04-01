package com.smart.accounting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.accounting.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
