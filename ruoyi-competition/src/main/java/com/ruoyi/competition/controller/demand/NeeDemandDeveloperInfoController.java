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
import com.ruoyi.competition.domain.vo.NeeDemandDeveloperInfoVo;
import com.ruoyi.competition.domain.bo.NeeDemandDeveloperInfoBo;
import com.ruoyi.competition.service.INeeDemandDeveloperInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 需求开发者信息
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/demandDeveloperInfo")
public class NeeDemandDeveloperInfoController extends BaseController {

    private final INeeDemandDeveloperInfoService iNeeDemandDeveloperInfoService;

    /**
     * 查询需求开发者信息列表
     */
//    @SaCheckPermission("demand:demandDeveloperInfo:list")
    @GetMapping("/list")
    public TableDataInfo<NeeDemandDeveloperInfoVo> list(NeeDemandDeveloperInfoBo bo, PageQuery pageQuery) {
        return iNeeDemandDeveloperInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出需求开发者信息列表
     */
//    @SaCheckPermission("demand:demandDeveloperInfo:export")
    @Log(title = "需求开发者信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeDemandDeveloperInfoBo bo, HttpServletResponse response) {
        List<NeeDemandDeveloperInfoVo> list = iNeeDemandDeveloperInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求开发者信息", NeeDemandDeveloperInfoVo.class, response);
    }

    /**
     * 获取需求开发者信息详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("demand:demandDeveloperInfo:query")
    @GetMapping("/{id}")
    public R<NeeDemandDeveloperInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeDemandDeveloperInfoService.queryById(id));
    }

    /**
     * 新增需求开发者信息
     */
//    @SaCheckPermission("demand:demandDeveloperInfo:add")
    @Log(title = "需求开发者信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeDemandDeveloperInfoBo bo) {
        return toAjax(iNeeDemandDeveloperInfoService.insertByBo(bo));
    }

    /**
     * 修改需求开发者信息
     */
//    @SaCheckPermission("demand:demandDeveloperInfo:edit")
    @Log(title = "需求开发者信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeDemandDeveloperInfoBo bo) {
        return toAjax(iNeeDemandDeveloperInfoService.updateByBo(bo));
    }

    /**
     * 删除需求开发者信息
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("demand:demandDeveloperInfo:remove")
    @Log(title = "需求开发者信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeDemandDeveloperInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
