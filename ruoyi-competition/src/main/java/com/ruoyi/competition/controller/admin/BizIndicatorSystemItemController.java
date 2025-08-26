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
import com.ruoyi.competition.domain.bo.BizIndicatorSystemItemBo;
import com.ruoyi.competition.domain.vo.BizIndicatorSystemItemVo;
import com.ruoyi.competition.service.IBizIndicatorSystemItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台接口————指标体系明细
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/indicatorSystemItem")
public class BizIndicatorSystemItemController extends BaseController {

    private final IBizIndicatorSystemItemService iBizIndicatorSystemItemService;

    /**
     * 查询指标体系明细列表
     */
    // @SaCheckPermission("competition:indicatorSystemItem:list")
    @GetMapping("/list")
    public TableDataInfo<BizIndicatorSystemItemVo> list(BizIndicatorSystemItemBo bo, PageQuery pageQuery) {
        return iBizIndicatorSystemItemService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出指标体系明细列表
     */
    // @SaCheckPermission("competition:indicatorSystemItem:export")
    @Log(title = "指标体系明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizIndicatorSystemItemBo bo, HttpServletResponse response) {
        List<BizIndicatorSystemItemVo> list = iBizIndicatorSystemItemService.queryList(bo);
        ExcelUtil.exportExcel(list, "指标体系明细", BizIndicatorSystemItemVo.class, response);
    }

    /**
     * 获取指标体系明细详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:indicatorSystemItem:query")
    @GetMapping("/{id}")
    public R<BizIndicatorSystemItemVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizIndicatorSystemItemService.queryById(id));
    }

    /**
     * 新增指标体系明细
     */
    // @SaCheckPermission("competition:indicatorSystemItem:add")
    @Log(title = "指标体系明细", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizIndicatorSystemItemBo bo) {
        return toAjax(iBizIndicatorSystemItemService.insertByBo(bo));
    }

    /**
     * 修改指标体系明细
     */
    // @SaCheckPermission("competition:indicatorSystemItem:edit")
    @Log(title = "指标体系明细", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizIndicatorSystemItemBo bo) {
        return toAjax(iBizIndicatorSystemItemService.updateByBo(bo));
    }

    /**
     * 删除指标体系明细
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:indicatorSystemItem:remove")
    @Log(title = "指标体系明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizIndicatorSystemItemService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
