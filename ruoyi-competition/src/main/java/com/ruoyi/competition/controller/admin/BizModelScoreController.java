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
import com.ruoyi.competition.domain.bo.BizModelScoreBo;
import com.ruoyi.competition.domain.vo.BizModelScoreVo;
import com.ruoyi.competition.service.IBizModelScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 模型评分
 *
 * @author ruoyi
 * @date 2025-09-17
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/bizModelScore")
public class BizModelScoreController extends BaseController {

    private final IBizModelScoreService iBizModelScoreService;

    /**
     * 查询模型评分列表
     */
    @GetMapping("/list")
    public TableDataInfo<BizModelScoreVo> list(BizModelScoreBo bo, PageQuery pageQuery) {
        return iBizModelScoreService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型评分列表
     */
    @Log(title = "模型评分", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizModelScoreBo bo, HttpServletResponse response) {
        List<BizModelScoreVo> list = iBizModelScoreService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型评分", BizModelScoreVo.class, response);
    }

    /**
     * 获取模型评分详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<BizModelScoreVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizModelScoreService.queryById(id));
    }

    /**
     * 新增模型评分
     */
    @Log(title = "模型评分", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizModelScoreBo bo) {
        return toAjax(iBizModelScoreService.insertByBo(bo));
    }

    /**
     * 修改模型评分
     */
    @Log(title = "模型评分", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizModelScoreBo bo) {
        return toAjax(iBizModelScoreService.updateByBo(bo));
    }

    /**
     * 删除模型评分
     *
     * @param ids 主键串
     */
    @Log(title = "模型评分", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizModelScoreService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
