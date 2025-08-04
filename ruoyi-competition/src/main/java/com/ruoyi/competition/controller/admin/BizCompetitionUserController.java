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
import com.ruoyi.competition.domain.vo.BizCompetitionUserVo;
import com.ruoyi.competition.domain.bo.BizCompetitionUserBo;
import com.ruoyi.competition.service.IBizCompetitionUserService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 赛事和人员关系
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionUser")
public class BizCompetitionUserController extends BaseController {

    private final IBizCompetitionUserService iBizCompetitionUserService;

    /**
     * 查询赛事和人员关系列表
     */
    // @SaCheckPermission("competition:competitionUser:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionUserVo> list(BizCompetitionUserBo bo, PageQuery pageQuery) {
        return iBizCompetitionUserService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事和人员关系列表
     */
    // @SaCheckPermission("competition:competitionUser:export")
    @Log(title = "赛事和人员关系", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionUserBo bo, HttpServletResponse response) {
        List<BizCompetitionUserVo> list = iBizCompetitionUserService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事和人员关系", BizCompetitionUserVo.class, response);
    }

    /**
     * 获取赛事和人员关系详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionUser:query")
    @GetMapping("/{id}")
    public R<BizCompetitionUserVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionUserService.queryById(id));
    }

    /**
     * 新增赛事和人员关系
     */
    // @SaCheckPermission("competition:competitionUser:add")
    @Log(title = "赛事和人员关系", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionUserBo bo) {
        return toAjax(iBizCompetitionUserService.insertByBo(bo));
    }

    /**
     * 修改赛事和人员关系
     */
    // @SaCheckPermission("competition:competitionUser:edit")
    @Log(title = "赛事和人员关系", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionUserBo bo) {
        return toAjax(iBizCompetitionUserService.updateByBo(bo));
    }

    /**
     * 删除赛事和人员关系
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionUser:remove")
    @Log(title = "赛事和人员关系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionUserService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
