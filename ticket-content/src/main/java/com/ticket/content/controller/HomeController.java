package com.ticket.content.controller;

import com.ticket.common.core.result.R;
import com.ticket.content.service.ContentService;
import com.ticket.content.vo.HomeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
@Api(tags = "首页接口")
public class HomeController {

    private final ContentService contentService;

    /**
     * 获取首页数据（热门节目 + 分类列表）
     */
    @GetMapping("/home")
    @ApiOperation("获取首页数据")
    public R<HomeVO> getHomeData() {
        HomeVO homeVO = contentService.getHomeData();
        return R.ok(homeVO);
    }
}
