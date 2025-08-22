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
import com.ruoyi.common.helper.LoginHelper;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.domain.bo.CompetitionModelReqBo;
import com.ruoyi.competition.domain.bo.PersonalHighScoreModelReqBo;
import com.ruoyi.competition.domain.bo.TeamHighScoreModelReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.IBizCompetitionModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理—————参赛作品
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/CompetitionModel")
public class BizCompetitionModelController extends BaseController {

    private final IBizCompetitionModelService iBizCompetitionModelService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * 查询模型列表
     */
    // @SaCheckPermission("competition:CompetitionModel:list")
    @PostMapping("/list")
    public TableDataInfo<BizCompetitionModelVo> list(@RequestBody CompetitionModelReqBo bo, PageQuery pageQuery) {
        BizCompetitionModelBo modelBo = new BizCompetitionModelBo();
        modelBo.setBizType(bo.getBizType());
        modelBo.setBizName(bo.getBizName());
        modelBo.setCompetitionName(bo.getCompetitionName());
        modelBo.setCompetitionTypeId(bo.getTypeId());
        modelBo.setCompetitionApplyUserId(LoginHelper.getUserId());
        return iBizCompetitionModelService.queryPageList(modelBo, pageQuery);
    }

    /**
     * 获取队伍最高分
     * @param bo
     */
    @PostMapping("/getTeamHighScoreList")
    public R<List<CompetitionTeamHighScoreModelVo>> getTeamHighScoreList(@RequestBody TeamHighScoreModelReqBo bo) {
        Long competitionId = bo.getCompetitionId();
        eventPublisher.publishEvent(new SynStatusEvent(this,competitionId));
        List<CompetitionTeamHighScoreModelVo> list = iBizCompetitionModelService.getTeamHighScoreList(bo);
        return R.ok(list);
    }

    /**
     * 获取个人最高分
     * @param bo
     */
    @PostMapping("/getPersonalHighScoreList")
    public R<List<CompetitionPersonalHighScoreModelVo>> getPersonalHighScoreList(@RequestBody PersonalHighScoreModelReqBo bo) {
        Long competitionId = bo.getCompetitionId();
        eventPublisher.publishEvent(new SynStatusEvent(this,competitionId));
        List<CompetitionPersonalHighScoreModelVo> list = iBizCompetitionModelService.getPersonalHighScoreList(bo);
        return R.ok(list);
    }


    /**
     * 导出模型列表
     */
    // @SaCheckPermission("competition:CompetitionModel:export")
    @Log(title = "模型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionModelBo bo, HttpServletResponse response) {
        List<BizCompetitionModelVo> list = iBizCompetitionModelService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型", BizCompetitionModelVo.class, response);
    }

    /**
     * 获取团队模型详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:CompetitionModel:query")
    @GetMapping("/teamDetail/{id}")
    public R<BizCompetitionTeamModelVo> teamDetail(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionModelService.teamDetail(id));
    }
    /**
     * 获取个人模型详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:CompetitionModel:query")
    @GetMapping("/personal/{id}")
    public R<BizCompetitionPersonalModelVo> personalDetail(@NotNull(message = "主键不能为空")
                                            @PathVariable Long id) {
        return R.ok(iBizCompetitionModelService.personalDetail(id));
    }

    /**
     * 新增模型
     */
    // @SaCheckPermission("competition:CompetitionModel:add")
    @Log(title = "模型", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionModelBo bo) {
        return toAjax(iBizCompetitionModelService.insertByBo(bo));
    }

    /**
     * 修改模型
     */
    // @SaCheckPermission("competition:CompetitionModel:edit")
    @Log(title = "模型", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionModelBo bo) {
        return toAjax(iBizCompetitionModelService.updateByBo(bo));
    }

    /**
     * 删除模型
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:CompetitionModel:remove")
    @Log(title = "模型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionModelService.deleteWithValidByIds(Arrays.asList(ids), true));
    }


    /**
     * 推送模型
     */
    @PostMapping("/push")
    public R<Void> push(@RequestParam Long id) {
        return toAjax(true);
    }


    /**
     * 发布模型
     */
    @PostMapping("/publish")
    public R<Void> publish(@RequestParam Long id) {
        return toAjax(true);
    }
}
