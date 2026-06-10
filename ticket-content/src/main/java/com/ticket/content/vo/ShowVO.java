package com.ticket.content.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 节目列表展示VO
 */
@Data
public class ShowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 节目ID */
    private Long id;

    /** 节目标题 */
    private String title;

    /** 所属分类ID */
    private Long categoryId;

    /** 分类名称 */
    private String categoryName;

    /** 封面图片URL */
    private String coverImage;

    /** 场馆名称 */
    private String venueName;

    /** 所在城市 */
    private String city;

    /** 演出开始时间 */
    private LocalDateTime startTime;

    /** 最低票价 */
    private BigDecimal minPrice;
}
