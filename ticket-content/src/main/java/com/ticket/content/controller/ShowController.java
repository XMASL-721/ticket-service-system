package com.ticket.content.controller;

import com.ticket.common.core.result.R;
import com.ticket.content.mapper.ShowMapper;
import com.ticket.content.service.ContentService;
import com.ticket.content.vo.ShowDetailVO;
import com.ticket.content.vo.ShowVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

import java.util.Collections;
import java.util.List;

/**
 * 节目控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/content/show")
@RequiredArgsConstructor
@Api(tags = "节目接口")
public class ShowController {

    private static final int DEFAULT_HOT_LIMIT = 8;

    private final ContentService contentService;
    private final ShowMapper showMapper;

    /**
     * 获取节目详情（包含场次和票档）
     */
    @GetMapping("/{id}")
    @ApiOperation("获取节目详情")
    public R<ShowDetailVO> getShowDetail(
            @ApiParam("节目ID") @PathVariable("id") Long id) {
        ShowDetailVO detail = contentService.getShowDetail(id);
        return R.ok(detail);
    }

    /**
     * 获取热门节目列表
     */
    @GetMapping("/hot")
    @ApiOperation("获取热门节目")
    public R<List<ShowVO>> getHotShows(
            @ApiParam("数量") @RequestParam(value = "limit", defaultValue = "8")
            @Min(value = 1) @Max(value = 20) Integer limit) {
        List<ShowVO> hotShows = showMapper.selectHotShows(limit != null ? limit : DEFAULT_HOT_LIMIT);
        return R.ok(hotShows != null ? hotShows : Collections.emptyList());
    }
}
