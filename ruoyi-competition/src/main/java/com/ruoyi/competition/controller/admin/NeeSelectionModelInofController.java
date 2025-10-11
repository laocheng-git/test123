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
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBo;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofVo;
import com.ruoyi.competition.service.INeeSelectionModelInofService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 模型遴选数据
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/selectionModelInof")
public class NeeSelectionModelInofController extends BaseController {

    private final INeeSelectionModelInofService iNeeSelectionModelInofService;

    /**
     * 查询模型遴选数据列表
     */
//    @SaCheckPermission("system:selectionModelInof:list")
    @GetMapping("/list")
    public TableDataInfo<NeeSelectionModelInofVo> list(NeeSelectionModelInofBo bo, PageQuery pageQuery) {
        return iNeeSelectionModelInofService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型遴选数据列表
     */
//    @SaCheckPermission("system:selectionModelInof:export")
    @Log(title = "模型遴选数据", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeSelectionModelInofBo bo, HttpServletResponse response) {
        List<NeeSelectionModelInofVo> list = iNeeSelectionModelInofService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型遴选数据", NeeSelectionModelInofVo.class, response);
    }

    /**
     * 获取模型遴选数据详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("system:selectionModelInof:query")
    @GetMapping("/{id}")
    public R<NeeSelectionModelInofVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeSelectionModelInofService.queryById(id));
    }

    /**
     * 新增模型遴选数据
     */
//    @SaCheckPermission("system:selectionModelInof:add")
    @Log(title = "模型遴选数据", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeSelectionModelInofBo bo) {
        return toAjax(iNeeSelectionModelInofService.insertByBo(bo));
    }

    /**
     * 修改模型遴选数据
     */
//    @SaCheckPermission("system:selectionModelInof:edit")
    @Log(title = "模型遴选数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeSelectionModelInofBo bo) {
        return toAjax(iNeeSelectionModelInofService.updateByBo(bo));
    }

    /**
     * 删除模型遴选数据
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("system:selectionModelInof:remove")
    @Log(title = "模型遴选数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeSelectionModelInofService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
