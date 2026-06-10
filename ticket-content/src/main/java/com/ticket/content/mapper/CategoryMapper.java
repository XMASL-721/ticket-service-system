package com.ticket.content.mapper;

import com.ticket.common.mybatis.BaseMapperX;
import com.ticket.content.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 分类 Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapperX<Category> {

    /**
     * 查询所有启用的分类（按 sort_order 升序）
     */
    List<Category> selectAllActive();
}
