package com.ruoyi.demand.controller;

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
import com.ruoyi.demand.domain.vo.NeeFileInfoVo;
import com.ruoyi.demand.domain.bo.NeeFileInfoBo;
import com.ruoyi.demand.service.INeeFileInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 需求文件
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/fileInfo")
public class NeeFileInfoController extends BaseController {

    private final INeeFileInfoService iNeeFileInfoService;

    /**
     * 查询需求文件列表
     */
    @SaCheckPermission("system:fileInfo:list")
    @GetMapping("/list")
    public TableDataInfo<NeeFileInfoVo> list(NeeFileInfoBo bo, PageQuery pageQuery) {
        return iNeeFileInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出需求文件列表
     */
    @SaCheckPermission("system:fileInfo:export")
    @Log(title = "需求文件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeFileInfoBo bo, HttpServletResponse response) {
        List<NeeFileInfoVo> list = iNeeFileInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求文件", NeeFileInfoVo.class, response);
    }

    /**
     * 获取需求文件详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("system:fileInfo:query")
    @GetMapping("/{id}")
    public R<NeeFileInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeFileInfoService.queryById(id));
    }

    /**
     * 新增需求文件
     */
    @SaCheckPermission("system:fileInfo:add")
    @Log(title = "需求文件", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeFileInfoBo bo) {
        return toAjax(iNeeFileInfoService.insertByBo(bo));
    }

    /**
     * 修改需求文件
     */
    @SaCheckPermission("system:fileInfo:edit")
    @Log(title = "需求文件", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeFileInfoBo bo) {
        return toAjax(iNeeFileInfoService.updateByBo(bo));
    }

    /**
     * 删除需求文件
     *
     * @param ids 主键串
     */
    @SaCheckPermission("system:fileInfo:remove")
    @Log(title = "需求文件", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeFileInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
