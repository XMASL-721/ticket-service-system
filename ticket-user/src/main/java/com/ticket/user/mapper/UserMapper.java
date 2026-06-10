package com.ticket.user.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper 接口
 * <p>
 * 继承 BaseMapperX 拥有基础 CRUD + 分页能力，
 * 自定义查询方法在 UserMapper.xml 中实现
 */
@Mapper
public interface UserMapper extends BaseMapperX<User> {

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户实体
     */
    User selectByIdWithDetails(@Param("id") Long id);

    /**
     * 根据用户名查询
     *
     * @param username 用户名
     * @return 用户实体
     */
    User selectByUsername(@Param("username") String username);

    /**
     * 根据手机号查询
     *
     * @param phone 手机号
     * @return 用户实体
     */
    User selectByPhone(@Param("phone") String phone);
}
