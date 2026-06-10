package com.ticket.content.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.content.entity.Show;
import com.ticket.content.vo.ShowVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 节目 Mapper
 */
@Mapper
public interface ShowMapper extends BaseMapperX<Show> {

    /**
     * 按分类分页查询节目列表（关联分类名称和最低价）
     *
     * @param page       分页参数
     * @param categoryId 分类ID
     * @return 分页结果
     */
    IPage<ShowVO> selectByCategoryId(Page<ShowVO> page, @Param("categoryId") Long categoryId);

    /**
     * 查询热门节目（按热度排序取前N条）
     *
     * @param limit 数量限制
     * @return 热门节目列表
     */
    List<ShowVO> selectHotShows(@Param("limit") int limit);

    /**
     * 查询节目详情（关联分类名称和最低价）
     *
     * @param showId 节目ID
     * @return 节目详情VO
     */
    ShowVO selectShowDetail(@Param("showId") Long showId);
}
