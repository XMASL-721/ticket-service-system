package com.ticket.common.core.page;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.io.Serializable;

/**
 * 分页查询参数基类
 * <p>
 * 所有分页查询的 DTO 继承此类，统一页码和每页条数
 * <p>
 * 使用示例：
 * <pre>
 * public class OrderPageQuery extends PageQuery {
 *     private Long userId;    // 扩展查询条件
 *     private Integer status;
 * }
 * </pre>
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码（从1开始） */
    @Min(value = 1, message = "页码最小为1")
    private Integer pageNum = 1;

    /** 每页条数（默认10，最大100） */
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private Integer pageSize = 10;

    /** 计算 SQL 偏移量（MyBatis-Plus 内部用） */
    public long offset() {
        return (long) (pageNum - 1) * pageSize;
    }
}
