package com.ticket.content.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 分类展示VO
 */
@Data
public class CategoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类ID */
    private Long id;

    /** 分类名称 */
    private String name;

    /** 分类图标URL */
    private String icon;

    /** 排序值 */
    private Integer sortOrder;
}
