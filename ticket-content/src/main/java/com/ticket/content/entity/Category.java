package com.ticket.content.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分类实体
 * <p>
 * 对应表：ticket_category
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_category")
public class Category extends BaseEntity {

    /** 分类名称 */
    private String name;

    /** 分类图标URL */
    private String icon;

    /** 排序值（越小越靠前） */
    private Integer sortOrder;

    /** 状态（1=启用，0=禁用） */
    private Integer status;
}
