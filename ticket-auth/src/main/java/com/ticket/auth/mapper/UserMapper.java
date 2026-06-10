package com.ticket.auth.mapper;

import com.ticket.auth.entity.User;
import com.ticket.common.mybatis.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapperX<User> {

    /**
     * 根据用户名查询（XML中实现）
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据手机号查询
     */
    User selectByPhone(@Param("phone") String phone);
}
