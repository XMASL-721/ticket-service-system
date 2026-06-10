package com.ticket.common.mybatis;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * Mapper 基接口 - 扩展 MyBatis-Plus 的 BaseMapper
 * <p>
 * 各业务的 Mapper 接口继承此类，自动拥有 CRUD + 分页能力
 * <p>
 * 使用示例：
 * <pre>
 * public interface OrderMapper extends BaseMapperX&lt;Order&gt; {
 *     // XML 中写自定义SQL
 *     List&lt;OrderVO&gt; selectOrderDetail(Page page, @Param("userId") Long userId);
 * }
 * </pre>
 *
 * @param <T> 实体类型
 */
public interface BaseMapperX<T> extends BaseMapper<T> {

    /**
     * 构建分页对象
     */
    default <P extends IPage<T>> P buildPage(int pageNum, int pageSize) {
        return (P) new Page<T>(pageNum, pageSize);
    }
}
