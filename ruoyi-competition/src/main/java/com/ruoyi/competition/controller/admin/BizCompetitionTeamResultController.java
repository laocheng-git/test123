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
import com.ruoyi.competition.domain.bo.BizCompetitionTeamResultBo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamResultVo;
import com.ruoyi.competition.service.IBizCompetitionTeamResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 赛事团队结果
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionTeamResult")
public class BizCompetitionTeamResultController extends BaseController {

    private final IBizCompetitionTeamResultService iBizCompetitionTeamResultService;

    /**
     * 查询赛事团队结果列表
     */
    // @SaCheckPermission("competition:competitionTeamResult:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionTeamResultVo> list(BizCompetitionTeamResultBo bo, PageQuery pageQuery) {
        return iBizCompetitionTeamResultService.queryPageList(bo, pageQuery);
    }

    /**
     * 获取赛事获奖名单
     * @param competitionId
     * @return
     */
    @GetMapping("/getList/{competitionId}")
    public R<List<BizCompetitionTeamResultVo>> getList(@PathVariable Long competitionId) {
        BizCompetitionTeamResultBo bo =new BizCompetitionTeamResultBo();
        bo.setCompetitionId(competitionId);
        return R.ok(iBizCompetitionTeamResultService.queryList(bo));
    }

    /**
     * 导出赛事团队结果列表
     */
    // @SaCheckPermission("competition:competitionTeamResult:export")
    @Log(title = "赛事团队结果", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionTeamResultBo bo, HttpServletResponse response) {
        List<BizCompetitionTeamResultVo> list = iBizCompetitionTeamResultService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事团队结果", BizCompetitionTeamResultVo.class, response);
    }

    /**
     * 获取赛事团队结果详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionTeamResult:query")
    @GetMapping("/{id}")
    public R<BizCompetitionTeamResultVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionTeamResultService.queryById(id));
    }

    /**
     * 新增赛事团队结果
     */
    // @SaCheckPermission("competition:competitionTeamResult:add")
    @Log(title = "赛事团队结果", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionTeamResultBo bo) {
        return toAjax(iBizCompetitionTeamResultService.insertByBo(bo));
    }

    /**
     * 修改赛事团队结果
     */
    // @SaCheckPermission("competition:competitionTeamResult:edit")
    @Log(title = "赛事团队结果", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionTeamResultBo bo) {
        return toAjax(iBizCompetitionTeamResultService.updateByBo(bo));
    }

    /**
     * 删除赛事团队结果
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionTeamResult:remove")
    @Log(title = "赛事团队结果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionTeamResultService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
