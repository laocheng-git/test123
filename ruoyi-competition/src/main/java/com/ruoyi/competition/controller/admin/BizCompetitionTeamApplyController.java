package com.ruoyi.competition.controller.admin;

import java.util.List;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamApplyVo;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamApplyBo;
import com.ruoyi.competition.service.IBizCompetitionTeamApplyService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 参赛队伍申请信息
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionTeamApply")
public class BizCompetitionTeamApplyController extends BaseController {

    private final IBizCompetitionTeamApplyService iBizCompetitionTeamApplyService;

    /**
     * 查询参赛队伍申请信息列表
     */
    // @SaCheckPermission("competition:competitionTeamApply:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionTeamApplyVo> list(BizCompetitionTeamApplyBo bo, PageQuery pageQuery) {
        return iBizCompetitionTeamApplyService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出参赛队伍申请信息列表
     */
    // @SaCheckPermission("competition:competitionTeamApply:export")
    @Log(title = "参赛队伍申请信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionTeamApplyBo bo, HttpServletResponse response) {
        List<BizCompetitionTeamApplyVo> list = iBizCompetitionTeamApplyService.queryList(bo);
        ExcelUtil.exportExcel(list, "参赛队伍申请信息", BizCompetitionTeamApplyVo.class, response);
    }

    /**
     * 获取参赛队伍申请信息详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionTeamApply:query")
    @GetMapping("/{id}")
    public R<BizCompetitionTeamApplyVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionTeamApplyService.queryById(id));
    }

    /**
     * 新增参赛队伍申请信息
     */
    // @SaCheckPermission("competition:competitionTeamApply:add")
    @Log(title = "参赛队伍申请信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionTeamApplyBo bo) {
        return toAjax(iBizCompetitionTeamApplyService.insertByBo(bo));
    }

    /**
     * 修改参赛队伍申请信息
     */
    // @SaCheckPermission("competition:competitionTeamApply:edit")
    @Log(title = "参赛队伍申请信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionTeamApplyBo bo) {
        return toAjax(iBizCompetitionTeamApplyService.updateByBo(bo));
    }

    /**
     * 删除参赛队伍申请信息
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionTeamApply:remove")
    @Log(title = "参赛队伍申请信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionTeamApplyService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
