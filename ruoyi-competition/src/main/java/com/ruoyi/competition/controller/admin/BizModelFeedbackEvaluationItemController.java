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
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationItemBo;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationItemVo;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 模型反馈评价明细
 *
 * @author ruoyi
 * @date 2025-08-27
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/modelFeedbackEvaluationItem")
public class BizModelFeedbackEvaluationItemController extends BaseController {

    private final IBizModelFeedbackEvaluationItemService iBizModelFeedbackEvaluationItemService;

    /**
     * 查询模型反馈评价明细列表
     */
    @GetMapping("/list")
    public TableDataInfo<BizModelFeedbackEvaluationItemVo> list(BizModelFeedbackEvaluationItemBo bo, PageQuery pageQuery) {
        return iBizModelFeedbackEvaluationItemService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型反馈评价明细列表
     */
    @Log(title = "模型反馈评价明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizModelFeedbackEvaluationItemBo bo, HttpServletResponse response) {
        List<BizModelFeedbackEvaluationItemVo> list = iBizModelFeedbackEvaluationItemService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型反馈评价明细", BizModelFeedbackEvaluationItemVo.class, response);
    }

    /**
     * 获取模型反馈评价明细详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<BizModelFeedbackEvaluationItemVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizModelFeedbackEvaluationItemService.queryById(id));
    }

    /**
     * 新增模型反馈评价明细
     */
    @Log(title = "模型反馈评价明细", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizModelFeedbackEvaluationItemBo bo) {
        return toAjax(iBizModelFeedbackEvaluationItemService.insertByBo(bo));
    }

    /**
     * 修改模型反馈评价明细
     */
    @Log(title = "模型反馈评价明细", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizModelFeedbackEvaluationItemBo bo) {
        return toAjax(iBizModelFeedbackEvaluationItemService.updateByBo(bo));
    }

    /**
     * 删除模型反馈评价明细
     *
     * @param ids 主键串
     */
    @Log(title = "模型反馈评价明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizModelFeedbackEvaluationItemService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
