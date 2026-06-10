package com.ticket.order.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 订单详情视图对象（包含票明细列表）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderDetailVO extends OrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 票明细列表 */
    private List<TicketInfo> tickets;

    /**
     * 票明细信息
     */
    @Data
    public static class TicketInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 座位信息 */
        private String seatInfo;

        /** 票码 */
        private String ticketCode;
    }
}
