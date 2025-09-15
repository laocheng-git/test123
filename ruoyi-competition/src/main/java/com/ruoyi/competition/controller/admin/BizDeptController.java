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
import com.ruoyi.competition.domain.bo.BizDeptBo;
import com.ruoyi.competition.domain.vo.BizDeptVo;
import com.ruoyi.competition.service.IBizDeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理接口 —— 部门信息
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/bizDept")
public class BizDeptController extends BaseController {

    private final IBizDeptService iBizDeptService;

    /**
     * 查询部门信息列表
     */
    @GetMapping("/list")
    public TableDataInfo<BizDeptVo> list(BizDeptBo bo, PageQuery pageQuery) {
        return iBizDeptService.queryPageList(bo, pageQuery);
    }

    /**
     * 根据单位查询部门——> 部门
     */
    @GetMapping("/queryByUnit")
    public R<List<BizDeptVo>> queryByUnit(@RequestParam(required = false) Long unitId) {
        return R.ok(iBizDeptService.queryByUnit(unitId));
    }

    /**
     * 导出部门信息列表
     */
    @Log(title = "部门信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizDeptBo bo, HttpServletResponse response) {
        List<BizDeptVo> list = iBizDeptService.queryList(bo);
        ExcelUtil.exportExcel(list, "部门信息", BizDeptVo.class, response);
    }

    /**
     * 获取部门信息详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<BizDeptVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizDeptService.queryById(id));
    }

    /**
     * 新增部门信息
     */
    @Log(title = "部门信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizDeptBo bo) {
        return toAjax(iBizDeptService.insertByBo(bo));
    }

    /**
     * 修改部门信息
     */
    @Log(title = "部门信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizDeptBo bo) {
        return toAjax(iBizDeptService.updateByBo(bo));
    }

    /**
     * 删除部门信息
     *
     * @param ids 主键串
     */
    @Log(title = "部门信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizDeptService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
