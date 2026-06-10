package com.ticket.content.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.content.entity.ShowSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 节目场次 Mapper
 */
@Mapper
public interface ShowSessionMapper extends BaseMapperX<ShowSession> {

    /**
     * 根据节目ID查询所有启用的场次
     *
     * @param showId 节目ID
     * @return 场次列表
     */
    List<ShowSession> selectByShowId(@Param("showId") Long showId);
}
