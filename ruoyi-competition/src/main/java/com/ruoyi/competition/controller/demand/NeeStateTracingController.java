package com.ruoyi.competition.controller.demand;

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
import com.ruoyi.competition.domain.vo.NeeStateTracingVo;
import com.ruoyi.competition.domain.bo.NeeStateTracingBo;
import com.ruoyi.competition.service.INeeStateTracingService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 需求状态追踪
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/stateTracing")
public class NeeStateTracingController extends BaseController {

    private final INeeStateTracingService iNeeStateTracingService;

    /**
     * 查询需求状态追踪列表
     */
//    @SaCheckPermission("demand:stateTracing:list")
    @GetMapping("/list")
    public TableDataInfo<NeeStateTracingVo> list(NeeStateTracingBo bo, PageQuery pageQuery) {
        return iNeeStateTracingService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出需求状态追踪列表
     */
//    @SaCheckPermission("demand:stateTracing:export")
    @Log(title = "需求状态追踪", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeStateTracingBo bo, HttpServletResponse response) {
        List<NeeStateTracingVo> list = iNeeStateTracingService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求状态追踪", NeeStateTracingVo.class, response);
    }

    /**
     * 获取需求状态追踪详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("demand:stateTracing:query")
    @GetMapping("/{id}")
    public R<NeeStateTracingVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeStateTracingService.queryById(id));
    }

    /**
     * 新增需求状态追踪
     */
//    @SaCheckPermission("demand:stateTracing:add")
    @Log(title = "需求状态追踪", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeStateTracingBo bo) {
        return toAjax(iNeeStateTracingService.insertByBo(bo));
    }

    /**
     * 修改需求状态追踪
     */
//    @SaCheckPermission("demand:stateTracing:edit")
    @Log(title = "需求状态追踪", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeStateTracingBo bo) {
        return toAjax(iNeeStateTracingService.updateByBo(bo));
    }

    /**
     * 删除需求状态追踪
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("demand:stateTracing:remove")
    @Log(title = "需求状态追踪", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeStateTracingService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
