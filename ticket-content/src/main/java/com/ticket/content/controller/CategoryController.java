package com.ticket.content.controller;

import com.ticket.common.core.page.PageResult;
import com.ticket.common.core.result.R;
import com.ticket.content.service.ContentService;
import com.ticket.content.vo.CategoryVO;
import com.ticket.content.vo.ShowVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.List;

/**
 * 分类控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/content/category")
@RequiredArgsConstructor
@Api(tags = "分类接口")
public class CategoryController {

    private final ContentService contentService;

    /**
     * 获取所有启用的分类列表
     */
    @GetMapping("/list")
    @ApiOperation("获取分类列表")
    public R<List<CategoryVO>> listCategories() {
        List<CategoryVO> categories = contentService.getCategoryList();
        return R.ok(categories);
    }

    /**
     * 按分类分页查询节目列表
     */
    @GetMapping("/{id}/shows")
    @ApiOperation("按分类查询节目列表")
    public R<PageResult<ShowVO>> listShowsByCategory(
            @ApiParam("分类ID") @PathVariable("id") Long id,
            @ApiParam("页码") @RequestParam(value = "pageNum", defaultValue = "1")
            @Min(value = 1, message = "页码最小为1") Integer pageNum,
            @ApiParam("每页条数") @RequestParam(value = "pageSize", defaultValue = "10")
            @Min(value = 1, message = "每页条数最小为1")
            @Max(value = 100, message = "每页条数最大为100") Integer pageSize) {
        PageResult<ShowVO> result = contentService.getShowListByCategory(id, pageNum, pageSize);
        return R.ok(result);
    }
}
