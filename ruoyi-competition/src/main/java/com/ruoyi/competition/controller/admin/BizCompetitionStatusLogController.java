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
import com.ruoyi.competition.domain.vo.BizCompetitionStatusLogVo;
import com.ruoyi.competition.domain.bo.BizCompetitionStatusLogBo;
import com.ruoyi.competition.service.IBizCompetitionStatusLogService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 赛事状态追踪
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionStatusLog")
public class BizCompetitionStatusLogController extends BaseController {

    private final IBizCompetitionStatusLogService iBizCompetitionStatusLogService;

    /**
     * 查询赛事状态追踪列表
     */
    // @SaCheckPermission("competition:competitionStatusLog:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionStatusLogVo> list(BizCompetitionStatusLogBo bo, PageQuery pageQuery) {
        return iBizCompetitionStatusLogService.queryPageList(bo, pageQuery);
    }


    /**
     * 查询赛事状态追踪列表 不分页
     */
    // @SaCheckPermission("competition:competitionStatusLog:list")
    @GetMapping("/queryList/{competitionId}")
    public R<List<BizCompetitionStatusLogVo>> queryList(@PathVariable Long competitionId) {
        BizCompetitionStatusLogBo bo = new BizCompetitionStatusLogBo();
        bo.setCompetitionId(competitionId);
        return R.ok(iBizCompetitionStatusLogService.queryList(bo));
    }

    /**
     * 导出赛事状态追踪列表
     */
    // @SaCheckPermission("competition:competitionStatusLog:export")
    @Log(title = "赛事状态追踪", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionStatusLogBo bo, HttpServletResponse response) {
        List<BizCompetitionStatusLogVo> list = iBizCompetitionStatusLogService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事状态追踪", BizCompetitionStatusLogVo.class, response);
    }

    /**
     * 获取赛事状态追踪详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionStatusLog:query")
    @GetMapping("/{id}")
    public R<BizCompetitionStatusLogVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionStatusLogService.queryById(id));
    }

    /**
     * 新增赛事状态追踪
     */
    // @SaCheckPermission("competition:competitionStatusLog:add")
    @Log(title = "赛事状态追踪", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionStatusLogBo bo) {
        return toAjax(iBizCompetitionStatusLogService.insertByBo(bo));
    }

    /**
     * 修改赛事状态追踪
     */
    // @SaCheckPermission("competition:competitionStatusLog:edit")
    @Log(title = "赛事状态追踪", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionStatusLogBo bo) {
        return toAjax(iBizCompetitionStatusLogService.updateByBo(bo));
    }

    /**
     * 删除赛事状态追踪
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionStatusLog:remove")
    @Log(title = "赛事状态追踪", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionStatusLogService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
