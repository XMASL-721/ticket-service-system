package com.ticket.common.mybatis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 自动配置
 * <p>
 * MapperScan 路径各服务自己指定，这里只放通用配置
 * 使用方在自己的启动类上添加 @MapperScan("com.ticket.xxx.mapper")
 */
@Configuration
public class MybatisAutoConfig {

}
