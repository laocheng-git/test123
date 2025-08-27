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
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationBo;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationCorrectBo;
import com.ruoyi.competition.domain.vo.BizModelFeedbackEvaluationVo;
import com.ruoyi.competition.domain.vo.FeedbackEvaluationCompareVO;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台接口————模型反馈评价
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/modelFeedbackEvaluation")
public class BizModelFeedbackEvaluationController extends BaseController {

    private final IBizModelFeedbackEvaluationService iBizModelFeedbackEvaluationService;

    /**
     * 查询模型反馈评价列表
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:list")
    @PostMapping("/list")
    public TableDataInfo<BizModelFeedbackEvaluationVo> list(@RequestBody BizModelFeedbackEvaluationBo bo, PageQuery pageQuery) {
        return iBizModelFeedbackEvaluationService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型反馈评价列表
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:export")
    @Log(title = "模型反馈评价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizModelFeedbackEvaluationBo bo, HttpServletResponse response) {
        List<BizModelFeedbackEvaluationVo> list = iBizModelFeedbackEvaluationService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型反馈评价", BizModelFeedbackEvaluationVo.class, response);
    }

    /**
     * 获取模型反馈评价详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:query")
    @GetMapping("/{id}")
    public R<BizModelFeedbackEvaluationVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizModelFeedbackEvaluationService.queryById(id));
    }

    /**
     * 新增模型反馈评价
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:add")
    @Log(title = "模型反馈评价", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizModelFeedbackEvaluationBo bo) {
        return toAjax(iBizModelFeedbackEvaluationService.insertByBo(bo));
    }

    /**
     * 修改模型反馈评价
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:edit")
    @Log(title = "模型反馈评价", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizModelFeedbackEvaluationBo bo) {
        return toAjax(iBizModelFeedbackEvaluationService.updateByBo(bo));
    }

    /**
     * 删除模型反馈评价
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:remove")
    @Log(title = "模型反馈评价", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizModelFeedbackEvaluationService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 人工校正
     * @param bo
     * @return
     */
    @Log(title = "模型反馈评价-人工校正", businessType = BusinessType.UPDATE)
    @PostMapping("/correct")
    public R<Void> correct(@RequestBody BizModelFeedbackEvaluationCorrectBo bo) {

        return toAjax(iBizModelFeedbackEvaluationService.correct(bo));
    }

    /**
     * 对比分析
     * @param ids
     * @return
     */
    @Log(title = "模型反馈评价-对比分析", businessType = BusinessType.OTHER)
    @PostMapping("/compare/{ids}")
    public R<FeedbackEvaluationCompareVO> compare(@PathVariable("ids") String ids) {

        return R.ok(iBizModelFeedbackEvaluationService.compare(ids));
    }
}
