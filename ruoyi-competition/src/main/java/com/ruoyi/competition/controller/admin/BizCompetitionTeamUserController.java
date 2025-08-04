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
import com.ruoyi.common.core.validate.QueryGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamUserVo;
import com.ruoyi.competition.domain.bo.BizCompetitionTeamUserBo;
import com.ruoyi.competition.service.IBizCompetitionTeamUserService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 参赛队伍成员
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionTeamUser")
public class BizCompetitionTeamUserController extends BaseController {

    private final IBizCompetitionTeamUserService iBizCompetitionTeamUserService;

    /**
     * 查询参赛队伍成员列表
     */
    // @SaCheckPermission("competition:competitionTeamUser:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionTeamUserVo> list(BizCompetitionTeamUserBo bo, PageQuery pageQuery) {
        return iBizCompetitionTeamUserService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出参赛队伍成员列表
     */
    // @SaCheckPermission("competition:competitionTeamUser:export")
    @Log(title = "参赛队伍成员", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionTeamUserBo bo, HttpServletResponse response) {
        List<BizCompetitionTeamUserVo> list = iBizCompetitionTeamUserService.queryList(bo);
        ExcelUtil.exportExcel(list, "参赛队伍成员", BizCompetitionTeamUserVo.class, response);
    }

    /**
     * 获取参赛队伍成员详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionTeamUser:query")
    @GetMapping("/{id}")
    public R<BizCompetitionTeamUserVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionTeamUserService.queryById(id));
    }

    /**
     * 新增参赛队伍成员
     */
    // @SaCheckPermission("competition:competitionTeamUser:add")
    @Log(title = "参赛队伍成员", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionTeamUserBo bo) {
        return toAjax(iBizCompetitionTeamUserService.insertByBo(bo));
    }

    /**
     * 修改参赛队伍成员
     */
    // @SaCheckPermission("competition:competitionTeamUser:edit")
    @Log(title = "参赛队伍成员", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionTeamUserBo bo) {
        return toAjax(iBizCompetitionTeamUserService.updateByBo(bo));
    }

    /**
     * 删除参赛队伍成员
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionTeamUser:remove")
    @Log(title = "参赛队伍成员", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionTeamUserService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
