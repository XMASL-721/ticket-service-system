package com.ticket.content.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 票档实体（票价等级）
 * <p>
 * 对应表：ticket_level
 * 每个场次可以有多个票档（如：VIP 880元、A档 580元、B档 380元）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_level")
public class TicketLevel extends BaseEntity {

    /** 所属节目ID */
    private Long showId;

    /** 所属场次ID */
    private Long sessionId;

    /** 票档名称（如"VIP"、"A档"） */
    private String levelName;

    /** 票档价格 */
    private BigDecimal price;

    /** 票档颜色（前端展示用，如"#FF6B6B"） */
    private String color;

    /** 票档描述 */
    private String description;

    /** 状态（1=启用，0=禁用） */
    private Integer status;
}
