package com.ruoyi.competition.controller.admin;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.bo.NeeSelectionModelInofBeforeBo;
import com.ruoyi.competition.domain.vo.NeeSelectionModelInofBeforeVo;
import com.ruoyi.competition.service.INeeSelectionModelInofBeforeService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 模型遴选数据(前）
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/selectionModelInofBefore")
public class NeeSelectionModelInofBeforeController extends BaseController {

    private final INeeSelectionModelInofBeforeService iNeeSelectionModelInofBeforeService;

    /**
     * 查询模型遴选数据(前）列表
     */
//    @SaCheckPermission("system:selectionModelInofBefore:list")
    @PostMapping("/list")
    public R<List<NeeSelectionModelInofBeforeVo>> list(@RequestBody @Validated NeeSelectionModelInofBeforeBo bo) {
        return R.ok(iNeeSelectionModelInofBeforeService.queryPageList(bo));
    }

    /**
     * 迭代模型列表(需求创建)
     */
//    @SaCheckPermission("demand:procedureInfo:list")
    @GetMapping("/iterativeModellist")
    public R<List<NeeSelectionModelInofBeforeVo>> iterativeModellist(NeeSelectionModelInofBeforeBo bo) {
        return R.ok(iNeeSelectionModelInofBeforeService.iterativeModellist(bo));
    }

    /**
     * 模型遴选综合检索
     */
//    @SaCheckPermission("demand:procedureInfo:list")
    @GetMapping("/comprehensiveRetrieval")
    public R<List<NeeSelectionModelInofBeforeVo>> comprehensiveRetrieval(NeeSelectionModelInofBeforeBo bo) {
        return R.ok(iNeeSelectionModelInofBeforeService.comprehensiveRetrieval(bo));
    }

    /**
     * 导出模型遴选数据(前）列表
     */
//    @SaCheckPermission("system:selectionModelInofBefore:export")
    @Log(title = "模型遴选数据(前）", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeSelectionModelInofBeforeBo bo, HttpServletResponse response) {
        List<NeeSelectionModelInofBeforeVo> list = iNeeSelectionModelInofBeforeService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型遴选数据(前）", NeeSelectionModelInofBeforeVo.class, response);
    }

    /**
     * 获取模型遴选数据(前）详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("system:selectionModelInofBefore:query")
    @GetMapping("/{id}")
    public R<NeeSelectionModelInofBeforeVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeSelectionModelInofBeforeService.queryById(id));
    }

    /**
     * 新增模型遴选数据(前）
     */
//    @SaCheckPermission("system:selectionModelInofBefore:add")
    @Log(title = "模型遴选数据(前）", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeSelectionModelInofBeforeBo bo) {
        return toAjax(iNeeSelectionModelInofBeforeService.insertByBo(bo));
    }

    /**
     * 修改模型遴选数据(前）
     */
//    @SaCheckPermission("system:selectionModelInofBefore:edit")
    @Log(title = "模型遴选数据(前）", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeSelectionModelInofBeforeBo bo) {
        return toAjax(iNeeSelectionModelInofBeforeService.updateByBo(bo));
    }

    /**
     * 删除模型遴选数据(前）
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("system:selectionModelInofBefore:remove")
    @Log(title = "模型遴选数据(前）", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeSelectionModelInofBeforeService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
