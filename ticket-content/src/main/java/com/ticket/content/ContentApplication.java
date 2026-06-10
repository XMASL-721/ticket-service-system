package com.ticket.content;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * 内容服务启动类
 * <p>
 * 负责首页、分类、节目详情等内容的查询
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.ticket.content.mapper")
@ComponentScan(basePackages = {"com.ticket.content", "com.ticket.common"})
public class ContentApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContentApplication.class, args);
    }
}
