package com.ruoyi.competition.controller.demand;

import java.util.List;
import java.util.Arrays;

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
import com.ruoyi.competition.domain.vo.ModIndicatorSystemInfoVo;
import com.ruoyi.competition.domain.bo.ModIndicatorSystemInfoBo;
import com.ruoyi.competition.service.IModIndicatorSystemInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 模型遴选指标体系
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/modelIndicator/indicatorSystemInfo")
public class ModIndicatorSystemInfoController extends BaseController {

    private final IModIndicatorSystemInfoService iModIndicatorSystemInfoService;

    /**
     * 查询模型遴选指标体系列表
     */
//    @SaCheckPermission("system:indicatorSystemInfo:list")
    @GetMapping("/list")
    public TableDataInfo<ModIndicatorSystemInfoVo> list(ModIndicatorSystemInfoBo bo, PageQuery pageQuery) {
        return iModIndicatorSystemInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型遴选指标体系列表
     */
//    @SaCheckPermission("system:indicatorSystemInfo:export")
    @Log(title = "模型遴选指标体系", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ModIndicatorSystemInfoBo bo, HttpServletResponse response) {
        List<ModIndicatorSystemInfoVo> list = iModIndicatorSystemInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型遴选指标体系", ModIndicatorSystemInfoVo.class, response);
    }

    /**
     * 获取模型遴选指标体系详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("system:indicatorSystemInfo:query")
    @GetMapping("/{id}")
    public R<ModIndicatorSystemInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iModIndicatorSystemInfoService.queryById(id));
    }

    /**
     * 新增模型遴选指标体系
     */
//    @SaCheckPermission("system:indicatorSystemInfo:add")
    @Log(title = "模型遴选指标体系", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ModIndicatorSystemInfoBo bo) {
        return toAjax(iModIndicatorSystemInfoService.insertByBo(bo));
    }

    /**
     * 修改模型遴选指标体系
     */
//    @SaCheckPermission("system:indicatorSystemInfo:edit")
    @Log(title = "模型遴选指标体系", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ModIndicatorSystemInfoBo bo) {
        return toAjax(iModIndicatorSystemInfoService.updateByBo(bo));
    }

    /**
     * 删除模型遴选指标体系
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("system:indicatorSystemInfo:remove")
    @Log(title = "模型遴选指标体系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iModIndicatorSystemInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 应用模型遴选指标体系
     *
     * @param id 主键
     */
    @Log(title = "模型遴选指标体系", businessType = BusinessType.UPDATE)
    @PutMapping("applayIndicatorSystem/{id}")
    public R<Void> applayIndicatorSystem(@NotNull(message = "请选择要应用的指标体系")
                          @PathVariable Long id) {
        return toAjax(iModIndicatorSystemInfoService.applayIndicatorSystem(id));
    }
}
