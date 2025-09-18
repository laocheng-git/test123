package com.ruoyi.competition.controller.admin;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.competition.domain.bo.BizModelFeedbackEvaluationCorrectBo;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBeforeBo;
import com.ruoyi.competition.domain.vo.FeedbackEvaluationCompareVO;
import com.ruoyi.competition.domain.vo.ModelCorrectDetailVO;
import com.ruoyi.competition.domain.vo.ModelDetailVO;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofBeforeVo;
import com.ruoyi.competition.service.IBizModelScoreService;
import com.ruoyi.competition.service.INeeSelectionModelInofBeforeService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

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

    private final INeeSelectionModelInofBeforeService modelInfoBeforeService;
    private final IBizModelScoreService bizModelScoreService;

    /**
     * 查询模型反馈评价列表
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:list")
    @PostMapping("/list")
    public TableDataInfo<NeeSelectionModelInofBeforeVo> list(@RequestBody NeeSelectionModelInofBeforeBo bo, PageQuery pageQuery) {
        return modelInfoBeforeService.pageList(bo, pageQuery);
    }

    /**
     * 获取模型反馈评价详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:query")
    @GetMapping("/{id}")
    public R<ModelDetailVO> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(bizModelScoreService.detail(id));
    }

    /**
     * 获取模型反馈评价详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:modelFeedbackEvaluation:query")
    @GetMapping("/getCorrect/{id}")
    public R<ModelCorrectDetailVO> getCorrectInfo(@NotNull(message = "主键不能为空")
                                    @PathVariable Long id) {
        return R.ok(bizModelScoreService.getCorrectInfo(id));
    }


    /**
     * 人工校正
     * @param bo
     * @return
     */
    @Log(title = "模型反馈评价-人工校正", businessType = BusinessType.UPDATE)
    @PostMapping("/correct")
    public R<Void> correct(@RequestBody BizModelFeedbackEvaluationCorrectBo bo) {

        return toAjax(bizModelScoreService.correct(bo));
    }

    /**
     * 对比分析
     * @param ids
     * @return
     */
    @Log(title = "模型反馈评价-对比分析", businessType = BusinessType.OTHER)
    @PostMapping("/compare/{ids}")
    public R<FeedbackEvaluationCompareVO> compare(@PathVariable("ids") Long[] ids) {

        return R.ok(bizModelScoreService.compare(ids));
    }
}
