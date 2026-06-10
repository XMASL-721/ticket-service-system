package com.ticket.content.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 节目详情VO（继承 ShowVO，扩展描述和场次信息）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ShowDetailVO extends ShowVO {

    private static final long serialVersionUID = 1L;

    /** 节目详细描述 */
    private String description;

    /** 场次列表（包含票档信息） */
    private List<SessionVO> sessions;
}
