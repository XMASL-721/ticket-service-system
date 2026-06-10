package com.ticket.content.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ticket.common.core.constant.Constants;
import com.ticket.common.core.enums.ErrorCode;
import com.ticket.common.core.exception.BusinessException;
import com.ticket.common.core.page.PageResult;
import com.ticket.common.redis.RedisUtil;
import com.ticket.content.entity.Category;
import com.ticket.content.entity.Show;
import com.ticket.content.entity.ShowSession;
import com.ticket.content.entity.TicketLevel;
import com.ticket.content.mapper.CategoryMapper;
import com.ticket.content.mapper.ShowMapper;
import com.ticket.content.mapper.ShowSessionMapper;
import com.ticket.content.mapper.TicketLevelMapper;
import com.ticket.content.service.ContentService;
import com.ticket.content.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 内容服务实现
 * <p>
 * 热门数据使用 Redis 缓存加速，降低数据库压力
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContentServiceImpl implements ContentService {

    private final CategoryMapper categoryMapper;
    private final ShowMapper showMapper;
    private final ShowSessionMapper showSessionMapper;
    private final TicketLevelMapper ticketLevelMapper;
    private final RedisUtil redisUtil;

    /** 首页数据缓存 key */
    private static final String REDIS_HOME_DATA = Constants.REDIS_PREFIX + "home:data";
    /** 分类列表缓存 key */
    private static final String REDIS_CATEGORY_LIST = Constants.REDIS_PREFIX + "category:list";
    /** 热门节目数量 */
    private static final int HOT_SHOW_LIMIT = 8;
    /** 缓存过期时间（分钟） */
    private static final long CACHE_EXPIRE_MINUTES = 10;

    @Override
    public HomeVO getHomeData() {
        // 尝试从缓存获取首页数据
        String cached = redisUtil.get(REDIS_HOME_DATA);
        if (cached != null) {
            log.debug("首页数据命中缓存");
            return JSONUtil.toBean(cached, HomeVO.class);
        }

        log.info("首页数据缓存未命中，查询数据库");
        HomeVO homeVO = new HomeVO();

        // 查询热门节目
        List<ShowVO> hotShows = showMapper.selectHotShows(HOT_SHOW_LIMIT);
        homeVO.setHotShows(hotShows != null ? hotShows : Collections.emptyList());

        // 查询分类列表
        List<CategoryVO> categories = getCategoryList();
        homeVO.setCategories(categories);

        // 写入缓存
        try {
            redisUtil.set(REDIS_HOME_DATA, JSONUtil.toJsonStr(homeVO), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("首页数据写入缓存失败: {}", e.getMessage());
        }

        return homeVO;
    }

    @Override
    public List<CategoryVO> getCategoryList() {
        // 尝试从缓存获取分类列表
        String cached = redisUtil.get(REDIS_CATEGORY_LIST);
        if (cached != null) {
            log.debug("分类列表命中缓存");
            return JSONUtil.toList(cached, CategoryVO.class);
        }

        log.info("分类列表缓存未命中，查询数据库");
        List<Category> categories = categoryMapper.selectAllActive();
        List<CategoryVO> categoryVOList = categories.stream().map(category -> {
            CategoryVO vo = new CategoryVO();
            BeanUtil.copyProperties(category, vo);
            return vo;
        }).collect(Collectors.toList());

        // 写入缓存
        try {
            redisUtil.set(REDIS_CATEGORY_LIST, JSONUtil.toJsonStr(categoryVOList), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("分类列表写入缓存失败: {}", e.getMessage());
        }

        return categoryVOList;
    }

    @Override
    public PageResult<ShowVO> getShowListByCategory(Long categoryId, Integer pageNum, Integer pageSize) {
        Page<ShowVO> page = new Page<>(pageNum, pageSize);
        IPage<ShowVO> result = showMapper.selectByCategoryId(page, categoryId);
        return PageResult.of(result);
    }

    @Override
    public ShowDetailVO getShowDetail(Long showId) {
        // 尝试从缓存获取节目详情
        String cacheKey = Constants.REDIS_SHOW_INFO + showId;
        String cached = redisUtil.get(cacheKey);
        if (cached != null) {
            log.debug("节目详情命中缓存: showId={}", showId);
            return JSONUtil.toBean(cached, ShowDetailVO.class);
        }

        log.info("节目详情缓存未命中，查询数据库: showId={}", showId);

        // 查询节目基本信息
        ShowVO showVO = showMapper.selectShowDetail(showId);
        if (showVO == null) {
            throw new BusinessException(ErrorCode.SHOW_NOT_FOUND);
        }

        // 转换为详情VO
        ShowDetailVO detailVO = new ShowDetailVO();
        BeanUtil.copyProperties(showVO, detailVO);

        // 补充描述信息（从原始表查询）
        Show show = showMapper.selectById(showId);
        if (show != null) {
            detailVO.setDescription(show.getDescription());
        }

        // 查询场次列表
        List<ShowSession> sessions = showSessionMapper.selectByShowId(showId);
        List<SessionVO> sessionVOList = new ArrayList<>();

        if (CollUtil.isNotEmpty(sessions)) {
            // 批量查询该节目下所有票档，按 sessionId 分组
            List<TicketLevel> allLevels = ticketLevelMapper.selectByShowId(showId);
            Map<Long, List<TicketLevel>> levelsBySession = allLevels.stream()
                    .collect(Collectors.groupingBy(TicketLevel::getSessionId));

            for (ShowSession session : sessions) {
                SessionVO sessionVO = new SessionVO();
                BeanUtil.copyProperties(session, sessionVO);

                // 组装该场次下的票档
                List<TicketLevel> levels = levelsBySession.getOrDefault(session.getId(), Collections.emptyList());
                List<TicketLevelVO> ticketLevelVOList = levels.stream().map(level -> {
                    TicketLevelVO levelVO = new TicketLevelVO();
                    BeanUtil.copyProperties(level, levelVO);
                    // 剩余库存默认为0，实际应从库存服务/Redis获取
                    levelVO.setRemainingStock(0);
                    return levelVO;
                }).collect(Collectors.toList());

                sessionVO.setTicketLevels(ticketLevelVOList);
                sessionVOList.add(sessionVO);
            }
        }

        detailVO.setSessions(sessionVOList);

        // 写入缓存
        try {
            redisUtil.set(cacheKey, JSONUtil.toJsonStr(detailVO), CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.warn("节目详情写入缓存失败: showId={}, error={}", showId, e.getMessage());
        }

        return detailVO;
    }
}
