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
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.competition.service.INeeDataSetService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 需求数据集
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/dataSet")
public class NeeDataSetController extends BaseController {

    private final INeeDataSetService iNeeDataSetService;

    /**
     * 查询需求数据集列表
     */
    @SaCheckPermission("demand:dataSet:list")
    @GetMapping("/list")
    public TableDataInfo<NeeDataSetVo> list(NeeDataSetBo bo, PageQuery pageQuery) {
        return iNeeDataSetService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出需求数据集列表
     */
    @SaCheckPermission("demand:dataSet:export")
    @Log(title = "需求数据集", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeDataSetBo bo, HttpServletResponse response) {
        List<NeeDataSetVo> list = iNeeDataSetService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求数据集", NeeDataSetVo.class, response);
    }

    /**
     * 获取需求数据集详细信息
     *
     * @param id 主键
     */
    @SaCheckPermission("demand:dataSet:query")
    @GetMapping("/{id}")
    public R<NeeDataSetVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeDataSetService.queryById(id));
    }

    /**
     * 新增需求数据集
     */
    @SaCheckPermission("demand:dataSet:add")
    @Log(title = "需求数据集", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeDataSetBo bo) {
        return toAjax(iNeeDataSetService.insertByBo(bo));
    }

    /**
     * 修改需求数据集
     */
    @SaCheckPermission("demand:dataSet:edit")
    @Log(title = "需求数据集", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeDataSetBo bo) {
        return toAjax(iNeeDataSetService.updateByBo(bo));
    }

    /**
     * 删除需求数据集
     *
     * @param ids 主键串
     */
    @SaCheckPermission("demand:dataSet:remove")
    @Log(title = "需求数据集", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeDataSetService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
