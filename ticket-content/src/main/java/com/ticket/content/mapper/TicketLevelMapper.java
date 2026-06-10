package com.ticket.content.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.content.entity.TicketLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 票档 Mapper
 */
@Mapper
public interface TicketLevelMapper extends BaseMapperX<TicketLevel> {

    /**
     * 根据场次ID查询所有启用的票档
     *
     * @param sessionId 场次ID
     * @return 票档列表
     */
    List<TicketLevel> selectBySessionId(@Param("sessionId") Long sessionId);

    /**
     * 根据节目ID查询所有启用的票档
     *
     * @param showId 节目ID
     * @return 票档列表
     */
    List<TicketLevel> selectByShowId(@Param("showId") Long showId);
}
