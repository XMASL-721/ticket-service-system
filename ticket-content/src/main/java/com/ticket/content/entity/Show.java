package com.ticket.content.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 节目实体（演出/赛事/展览等）
 * <p>
 * 对应表：ticket_show
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_show")
public class Show extends BaseEntity {

    /** 节目标题 */
    private String title;

    /** 所属分类ID */
    private Long categoryId;

    /** 封面图片URL */
    private String coverImage;

    /** 节目描述 */
    private String description;

    /** 场馆名称 */
    private String venueName;

    /** 场馆地址 */
    private String address;

    /** 所在城市 */
    private String city;

    /** 演出开始时间 */
    private LocalDateTime startTime;

    /** 演出结束时间 */
    private LocalDateTime endTime;

    /** 状态（1=上架，0=下架） */
    private Integer status;
}
