package com.ticket.content.service;

import com.ticket.common.core.page.PageResult;
import com.ticket.content.vo.CategoryVO;
import com.ticket.content.vo.HomeVO;
import com.ticket.content.vo.ShowDetailVO;
import com.ticket.content.vo.ShowVO;

import java.util.List;

/**
 * 内容服务接口
 * <p>
 * 提供首页数据、分类列表、节目分页查询、节目详情等能力
 */
public interface ContentService {

    /**
     * 获取首页数据（热门节目 + 分类列表）
     *
     * @return 首页数据
     */
    HomeVO getHomeData();

    /**
     * 获取所有启用的分类列表
     *
     * @return 分类列表
     */
    List<CategoryVO> getCategoryList();

    /**
     * 按分类分页查询节目列表
     *
     * @param categoryId 分类ID
     * @param pageNum    页码
     * @param pageSize   每页条数
     * @return 分页节目列表
     */
    PageResult<ShowVO> getShowListByCategory(Long categoryId, Integer pageNum, Integer pageSize);

    /**
     * 获取节目详情（包含场次和票档信息）
     *
     * @param showId 节目ID
     * @return 节目详情
     */
    ShowDetailVO getShowDetail(Long showId);
}
