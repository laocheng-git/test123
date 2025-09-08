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
import com.ruoyi.competition.domain.vo.ModIndicatorInfoVo;
import com.ruoyi.competition.domain.bo.ModIndicatorInfoBo;
import com.ruoyi.competition.service.IModIndicatorInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 模型遴选指标
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/modelIndicator/indicatorInfo")
public class ModIndicatorInfoController extends BaseController {

    private final IModIndicatorInfoService iModIndicatorInfoService;

    /**
     * 查询模型遴选指标列表
     */
//    @SaCheckPermission("system:indicatorInfo:list")
    @GetMapping("/list")
    public TableDataInfo<ModIndicatorInfoVo> list(ModIndicatorInfoBo bo, PageQuery pageQuery) {
        return iModIndicatorInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型遴选指标列表
     */
//    @SaCheckPermission("system:indicatorInfo:export")
    @Log(title = "模型遴选指标", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(ModIndicatorInfoBo bo, HttpServletResponse response) {
        List<ModIndicatorInfoVo> list = iModIndicatorInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型遴选指标", ModIndicatorInfoVo.class, response);
    }

    /**
     * 获取模型遴选指标详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("system:indicatorInfo:query")
    @GetMapping("/{id}")
    public R<ModIndicatorInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iModIndicatorInfoService.queryById(id));
    }

    /**
     * 新增模型遴选指标
     */
//    @SaCheckPermission("system:indicatorInfo:add")
    @Log(title = "模型遴选指标", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody ModIndicatorInfoBo bo) {
        return toAjax(iModIndicatorInfoService.insertByBo(bo));
    }

    /**
     * 修改模型遴选指标
     */
//    @SaCheckPermission("system:indicatorInfo:edit")
    @Log(title = "模型遴选指标", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody ModIndicatorInfoBo bo) {
        return toAjax(iModIndicatorInfoService.updateByBo(bo));
    }

    /**
     * 删除模型遴选指标
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("system:indicatorInfo:remove")
    @Log(title = "模型遴选指标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iModIndicatorInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
