package com.ticket.content.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ticket.common.core.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 节目场次实体
 * <p>
 * 对应表：ticket_show_session
 * 一个节目可以有多个场次（如：2026-06-10 19:30场、2026-06-11 14:00场）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ticket_show_session")
public class ShowSession extends BaseEntity {

    /** 所属节目ID */
    private Long showId;

    /** 场次名称（如"2026年6月10日 19:30场"） */
    private String sessionName;

    /** 场次开始时间 */
    private LocalDateTime startTime;

    /** 场次结束时间 */
    private LocalDateTime endTime;

    /** 状态（1=启用，0=禁用） */
    private Integer status;
}
