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
import com.ruoyi.competition.domain.bo.RDeptPersonBo;
import com.ruoyi.competition.domain.vo.RDeptPersonVo;
import com.ruoyi.competition.service.IRDeptPersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 人员部门关联
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/rDeptPerson")
public class RDeptPersonController extends BaseController {

    private final IRDeptPersonService iRDeptPersonService;

    /**
     * 查询人员部门关联列表
     */
    @GetMapping("/list")
    public TableDataInfo<RDeptPersonVo> list(RDeptPersonBo bo, PageQuery pageQuery) {
        return iRDeptPersonService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出人员部门关联列表
     */
    @Log(title = "人员部门关联", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(RDeptPersonBo bo, HttpServletResponse response) {
        List<RDeptPersonVo> list = iRDeptPersonService.queryList(bo);
        ExcelUtil.exportExcel(list, "人员部门关联", RDeptPersonVo.class, response);
    }

    /**
     * 获取人员部门关联详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<RDeptPersonVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iRDeptPersonService.queryById(id));
    }

    /**
     * 新增人员部门关联
     */
    @Log(title = "人员部门关联", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody RDeptPersonBo bo) {
        return toAjax(iRDeptPersonService.insertByBo(bo));
    }

    /**
     * 修改人员部门关联
     */
    @Log(title = "人员部门关联", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody RDeptPersonBo bo) {
        return toAjax(iRDeptPersonService.updateByBo(bo));
    }

    /**
     * 删除人员部门关联
     *
     * @param ids 主键串
     */
    @Log(title = "人员部门关联", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iRDeptPersonService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
