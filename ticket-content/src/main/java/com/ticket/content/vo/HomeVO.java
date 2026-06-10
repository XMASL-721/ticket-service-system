package com.ticket.content.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 首页数据VO
 */
@Data
public class HomeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 热门节目列表 */
    private List<ShowVO> hotShows;

    /** 分类列表 */
    private List<CategoryVO> categories;
}
