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
import com.ruoyi.competition.domain.vo.NeeTemplateInfoVo;
import com.ruoyi.competition.domain.bo.NeeTemplateInfoBo;
import com.ruoyi.competition.service.INeeTemplateInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 需求模板
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/templateInfo")
public class NeeTemplateInfoController extends BaseController {

    private final INeeTemplateInfoService iNeeTemplateInfoService;

    /**
     * 查询需求模板列表
     */
//    @SaCheckPermission("demand:templateInfo:list")
    @GetMapping("/list")
    public TableDataInfo<NeeTemplateInfoVo> list(NeeTemplateInfoBo bo, PageQuery pageQuery) {
        return iNeeTemplateInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出需求模板列表
     */
//    @SaCheckPermission("demand:templateInfo:export")
    @Log(title = "需求模板", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeTemplateInfoBo bo, HttpServletResponse response) {
        List<NeeTemplateInfoVo> list = iNeeTemplateInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求模板", NeeTemplateInfoVo.class, response);
    }

    /**
     * 获取需求模板详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("demand:templateInfo:query")
    @GetMapping("/{id}")
    public R<NeeTemplateInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeTemplateInfoService.queryById(id));
    }

    /**
     * 新增需求模板
     */
//    @SaCheckPermission("demand:templateInfo:add")
    @Log(title = "需求模板", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeTemplateInfoBo bo) {
        return toAjax(iNeeTemplateInfoService.insertByBo(bo));
    }

    /**
     * 修改需求模板
     */
//    @SaCheckPermission("demand:templateInfo:edit")
    @Log(title = "需求模板", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeTemplateInfoBo bo) {
        return toAjax(iNeeTemplateInfoService.updateByBo(bo));
    }

    /**
     * 删除需求模板
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("demand:templateInfo:remove")
    @Log(title = "需求模板", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeTemplateInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
