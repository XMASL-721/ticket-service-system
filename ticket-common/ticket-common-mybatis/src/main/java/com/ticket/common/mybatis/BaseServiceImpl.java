package com.ticket.common.mybatis;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * Service 实现基类
 * <p>
 * 各业务 ServiceImpl 继承此类，自动拥有 MyBatis-Plus 的 Service 层能力
 * <p>
 * 使用示例：
 * <pre>
 * public class OrderServiceImpl
 *     extends BaseServiceImpl&lt;OrderMapper, Order&gt;
 *     implements OrderService {
 *     // 业务逻辑
 * }
 * </pre>
 *
 * @param <M> Mapper 类型
 * @param <T> 实体类型
 */
@Slf4j
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T>
        extends ServiceImpl<M, T> {

}
