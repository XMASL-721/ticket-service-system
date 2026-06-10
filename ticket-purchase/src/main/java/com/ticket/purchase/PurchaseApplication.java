package com.ticket.purchase;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 购票服务启动类
 * <p>
 * 高并发抢票核心服务，四层一致性保障架构：
 * 第一层：Redis Lua 脚本原子扣减库存（挡掉99%的请求）
 * 第二层：本地消息表 + Kafka 异步创建订单（削峰填谷）
 * 第三层：定时任务补偿重试（保证消息最终投递成功）
 * 第四层：Redis vs DB 库存对账（兜底纠错，防止超卖或少卖）
 *
 * @author ticket-platform
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
@MapperScan("com.ticket.purchase.mapper")
@ComponentScan(basePackages = {"com.ticket.purchase", "com.ticket.common"})
public class PurchaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(PurchaseApplication.class, args);
    }
}
