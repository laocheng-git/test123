package com.ruoyi.competition.controller.admin;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.bo.NeeDeveloperScoreBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperScoreVo;
import com.ruoyi.competition.service.INeeDeveloperScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 开发者遴选计算分数
 *
 * @author ruoyi
 * @date 2025-09-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/developerScore")
public class NeeDeveloperScoreController extends BaseController {

    private final INeeDeveloperScoreService iNeeDeveloperScoreService;

    /**
     * 查询开发者遴选计算分数列表
     */
    @GetMapping("/list")
    public TableDataInfo<NeeDeveloperScoreVo> list(NeeDeveloperScoreBo bo, PageQuery pageQuery) {
        return iNeeDeveloperScoreService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出开发者遴选计算分数列表
     */
    @Log(title = "开发者遴选计算分数", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeDeveloperScoreBo bo, HttpServletResponse response) {
        List<NeeDeveloperScoreVo> list = iNeeDeveloperScoreService.queryList(bo);
        ExcelUtil.exportExcel(list, "开发者遴选计算分数", NeeDeveloperScoreVo.class, response);
    }

    /**
     * 获取开发者遴选计算分数详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<NeeDeveloperScoreVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeDeveloperScoreService.queryById(id));
    }

    /**
     * 新增开发者遴选计算分数
     */
    @Log(title = "开发者遴选计算分数", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeDeveloperScoreBo bo) {
        return toAjax(iNeeDeveloperScoreService.insertByBo(bo));
    }

    /**
     * 修改开发者遴选计算分数
     */
    @Log(title = "开发者遴选计算分数", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeDeveloperScoreBo bo) {
        return toAjax(iNeeDeveloperScoreService.updateByBo(bo));
    }

    /**
     * 删除开发者遴选计算分数
     *
     * @param ids 主键串
     */
    @Log(title = "开发者遴选计算分数", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeDeveloperScoreService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
