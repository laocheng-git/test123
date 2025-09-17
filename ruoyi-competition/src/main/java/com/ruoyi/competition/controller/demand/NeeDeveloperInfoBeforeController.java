package com.ruoyi.competition.controller.demand;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.bo.NeeDeveloperInfoBeforeBo;
import com.ruoyi.competition.domain.vo.NeeDeveloperInfoBeforeVo;
import com.ruoyi.competition.service.INeeDeveloperInfoBeforeService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 需求开发者信息(前)
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/developerInfoBefore")
public class NeeDeveloperInfoBeforeController extends BaseController {

    private final INeeDeveloperInfoBeforeService iNeeDeveloperInfoBeforeService;

    /**
     * 查询需求开发者信息(前)列表
     */
//    @SaCheckPermission("system:developerInfoBefore:list")
    @GetMapping("/list")
    public TableDataInfo<NeeDeveloperInfoBeforeVo> list(NeeDeveloperInfoBeforeBo bo, PageQuery pageQuery) {
        return iNeeDeveloperInfoBeforeService.queryPageList(bo, pageQuery);
    }

    /**
     * 开发者遴选综合检索
     */
//    @SaCheckPermission("system:developerInfoBefore:list")
    @GetMapping("/iterativeDeveloperlist")
    public R<List<NeeDeveloperInfoBeforeVo>> iterativeDeveloperByKeyword(@RequestParam String keyword) {
        if (StringUtils.isBlank(keyword)) {
            throw new RuntimeException("关键词不能为空");
        }
        return R.ok(iNeeDeveloperInfoBeforeService.iterativeDeveloperByKeyword(keyword));
    }


    /**
     * 导出需求开发者信息(前)列表
     */
//    @SaCheckPermission("system:developerInfoBefore:export")
    @Log(title = "需求开发者信息(前)", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeDeveloperInfoBeforeBo bo, HttpServletResponse response) {
        List<NeeDeveloperInfoBeforeVo> list = iNeeDeveloperInfoBeforeService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求开发者信息(前)", NeeDeveloperInfoBeforeVo.class, response);
    }

    /**
     * 获取需求开发者信息(前)详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("system:developerInfoBefore:query")
    @GetMapping("/{id}")
    public R<NeeDeveloperInfoBeforeVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeDeveloperInfoBeforeService.queryById(id));
    }

    /**
     * 新增需求开发者信息(前)
     */
//    @SaCheckPermission("system:developerInfoBefore:add")
    @Log(title = "需求开发者信息(前)", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeDeveloperInfoBeforeBo bo) {
        return toAjax(iNeeDeveloperInfoBeforeService.insertByBo(bo));
    }

    /**
     * 修改需求开发者信息(前)
     */
//    @SaCheckPermission("system:developerInfoBefore:edit")
    @Log(title = "需求开发者信息(前)", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeDeveloperInfoBeforeBo bo) {
        return toAjax(iNeeDeveloperInfoBeforeService.updateByBo(bo));
    }

    /**
     * 删除需求开发者信息(前)
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("system:developerInfoBefore:remove")
    @Log(title = "需求开发者信息(前)", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeDeveloperInfoBeforeService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
