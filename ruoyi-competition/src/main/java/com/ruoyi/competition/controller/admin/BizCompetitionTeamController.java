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
import com.ruoyi.competition.domain.bo.BizCompetitionTeamBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamVo;
import com.ruoyi.competition.domain.vo.CompetitionTeamDetailVo;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理—————参赛队伍
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionTeam")
public class BizCompetitionTeamController extends BaseController {

    private final IBizCompetitionTeamService iBizCompetitionTeamService;

    /**
     * 查询参赛队伍列表
     */
    // @SaCheckPermission("competition:competitionTeam:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionTeamVo> list(BizCompetitionTeamBo bo, PageQuery pageQuery) {
        return iBizCompetitionTeamService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出参赛队伍列表
     */
    // @SaCheckPermission("competition:competitionTeam:export")
    @Log(title = "参赛队伍", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionTeamBo bo, HttpServletResponse response) {
        List<BizCompetitionTeamVo> list = iBizCompetitionTeamService.queryList(bo);
        ExcelUtil.exportExcel(list, "参赛队伍", BizCompetitionTeamVo.class, response);
    }

    /**
     * 获取参赛队伍详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionTeam:query")
    @GetMapping("/{id}")
    public R<BizCompetitionTeamVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionTeamService.queryById(id));
    }

    /**
     * 获取团队详情
     * @param modelId
     * @param competitionId
     * @param teamId
     * @return
     */
    @GetMapping("/detail/{modelId}/{competitionId}/{teamId}")
    public R<CompetitionTeamDetailVo> getDetailInfo(@PathVariable Long modelId,
                                           @PathVariable Long competitionId,
                                           @PathVariable Long teamId) {
        return R.ok(iBizCompetitionTeamService.getDetailInfo(modelId, competitionId, teamId));
    }


    /**
     * 新增参赛队伍
     */
    // @SaCheckPermission("competition:competitionTeam:add")
    @Log(title = "参赛队伍", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionTeamBo bo) {
        return toAjax(iBizCompetitionTeamService.insertByBo(bo));
    }

    /**
     * 修改参赛队伍
     */
    // @SaCheckPermission("competition:competitionTeam:edit")
    @Log(title = "参赛队伍", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionTeamBo bo) {
        return toAjax(iBizCompetitionTeamService.updateByBo(bo));
    }

    /**
     * 删除参赛队伍
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionTeam:remove")
    @Log(title = "参赛队伍", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionTeamService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
