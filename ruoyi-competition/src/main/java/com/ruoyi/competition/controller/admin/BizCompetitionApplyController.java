package com.ruoyi.competition.controller.admin;

import cn.hutool.core.bean.BeanUtil;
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
import com.ruoyi.competition.domain.bo.BizCompetitionApplyBo;
import com.ruoyi.competition.domain.bo.BizCompetitionInfoApplyApprovalBo;
import com.ruoyi.competition.domain.bo.CompetitionApplyReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionApplyVo;
import com.ruoyi.competition.service.IBizCompetitionApplyService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理接口————参赛报名
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionApply")
public class BizCompetitionApplyController extends BaseController {

    private final IBizCompetitionApplyService iBizCompetitionApplyService;

    /**
     * 查询参赛报名列表
     */
    // @SaCheckPermission("competition:competitionApply:list")
    @PostMapping("/list")
    public TableDataInfo<BizCompetitionApplyVo> list(@RequestBody CompetitionApplyReqBo bo, PageQuery pageQuery) {
        BizCompetitionApplyBo applyBo = new BizCompetitionApplyBo();
        BeanUtil.copyProperties(bo, applyBo);
        applyBo.setCompetitionCreateId(LoginHelper.getUserId());
        return iBizCompetitionApplyService.queryPageList(applyBo, pageQuery);
    }

    /**
     * 导出参赛报名列表
     */
    // @SaCheckPermission("competition:competitionApply:export")
    @Log(title = "参赛报名", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionApplyBo bo, HttpServletResponse response) {
        List<BizCompetitionApplyVo> list = iBizCompetitionApplyService.queryList(bo);
        ExcelUtil.exportExcel(list, "参赛报名", BizCompetitionApplyVo.class, response);
    }

    /**
     * 获取参赛报名详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionApply:query")
    @GetMapping("/{id}")
    public R<BizCompetitionApplyVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionApplyService.queryById(id));
    }

    /**
     * 新增参赛报名
     */
    // @SaCheckPermission("competition:competitionApply:add")
    @Log(title = "参赛报名", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionApplyBo bo) {
        return toAjax(iBizCompetitionApplyService.insertByBo(bo));
    }

    /**
     * 修改参赛报名
     */
    // @SaCheckPermission("competition:competitionApply:edit")
    @Log(title = "参赛报名", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionApplyBo bo) {
        return toAjax(iBizCompetitionApplyService.updateByBo(bo));
    }

    /**
     * 删除参赛报名
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionApply:remove")
    @Log(title = "参赛报名", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionApplyService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 审核通过
     */
    // @SaCheckPermission("competition:competitionApply:approval")
    @Log(title = "赛事报名审核通过", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/approvalPass")
    public R<Void> approvalPass(@Validated(AddGroup.class) @RequestBody BizCompetitionInfoApplyApprovalBo bo) {
        return toAjax(iBizCompetitionApplyService.approvalPass(bo));
    }


    /**
     * 审核驳回
     */
    // @SaCheckPermission("competition:competitionApply:approval")
    @Log(title = "赛事报名审核驳回", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/approvalReject")
    public R<Void> approvalReject(@Validated(AddGroup.class) @RequestBody BizCompetitionInfoApplyApprovalBo bo) {
        return toAjax(iBizCompetitionApplyService.approvalReject(bo));
    }
}
