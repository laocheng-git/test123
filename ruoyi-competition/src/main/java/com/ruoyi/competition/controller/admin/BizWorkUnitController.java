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
import com.ruoyi.competition.domain.bo.BizWorkUnitBo;
import com.ruoyi.competition.domain.vo.BizWorkUnitVo;
import com.ruoyi.competition.service.IBizWorkUnitService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理接口——单位信息
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/bizWorkUnit")
public class BizWorkUnitController extends BaseController {

    private final IBizWorkUnitService iBizWorkUnitService;

    /**
     * 查询单位信息列表
     */
    @GetMapping("/list")
    public TableDataInfo<BizWorkUnitVo> list(BizWorkUnitBo bo, PageQuery pageQuery) {
        return iBizWorkUnitService.queryPageList(bo, pageQuery);
    }


    /**
     * 根据点位查询单位-联动效果
     */
    @GetMapping("/queryByLocation")
    public R<List<BizWorkUnitVo>> queryByLocation(@RequestParam(required = false) Long locationVal) {
        return R.ok(iBizWorkUnitService.queryByLocation(locationVal));
    }

    /**
     * 导出单位信息列表
     */
    @Log(title = "单位信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizWorkUnitBo bo, HttpServletResponse response) {
        List<BizWorkUnitVo> list = iBizWorkUnitService.queryList(bo);
        ExcelUtil.exportExcel(list, "单位信息", BizWorkUnitVo.class, response);
    }

    /**
     * 获取单位信息详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<BizWorkUnitVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizWorkUnitService.queryById(id));
    }

    /**
     * 新增单位信息
     */
    @Log(title = "单位信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizWorkUnitBo bo) {
        return toAjax(iBizWorkUnitService.insertByBo(bo));
    }

    /**
     * 修改单位信息
     */
    @Log(title = "单位信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizWorkUnitBo bo) {
        return toAjax(iBizWorkUnitService.updateByBo(bo));
    }

    /**
     * 删除单位信息
     *
     * @param ids 主键串
     */
    @Log(title = "单位信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizWorkUnitService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
