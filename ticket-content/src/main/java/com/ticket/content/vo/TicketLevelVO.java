package com.ticket.content.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 票档展示VO
 */
@Data
public class TicketLevelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 票档ID */
    private Long id;

    /** 票档名称 */
    private String levelName;

    /** 票档价格 */
    private BigDecimal price;

    /** 票档颜色 */
    private String color;

    /** 剩余库存 */
    private Integer remainingStock;
}
