package com.ticket.content.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 场次展示VO
 */
@Data
public class SessionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 场次ID */
    private Long id;

    /** 场次名称 */
    private String sessionName;

    /** 场次开始时间 */
    private LocalDateTime startTime;

    /** 场次结束时间 */
    private LocalDateTime endTime;

    /** 状态（1=启用，0=禁用） */
    private Integer status;

    /** 该场次下的票档列表 */
    private List<TicketLevelVO> ticketLevels;
}
