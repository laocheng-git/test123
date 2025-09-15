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
import com.ruoyi.competition.domain.bo.BizIndicatorInfoBo;
import com.ruoyi.competition.domain.bo.IndicatorInfoReqBo;
import com.ruoyi.competition.domain.vo.BizIndicatorInfoVo;
import com.ruoyi.competition.domain.vo.IndicatorInfoTreeVo;
import com.ruoyi.competition.service.IBizIndicatorInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理——————————指标信息
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/bizIndicatorInfo")
public class BizIndicatorInfoController extends BaseController {

    private final IBizIndicatorInfoService iBizIndicatorInfoService;

    /**
     * 查询指标信息列表
     */
    @GetMapping("/list")
    public TableDataInfo<BizIndicatorInfoVo> list(BizIndicatorInfoBo bo, PageQuery pageQuery) {
        return iBizIndicatorInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 查看指标信息数据
     * @param bo
     * @return
     */
    @PostMapping("/queryList")
    public R<List<BizIndicatorInfoVo>> queryList(@RequestBody IndicatorInfoReqBo bo) {
        List<BizIndicatorInfoVo> list = iBizIndicatorInfoService.queryBizList(bo);
        return R.ok(list);
    }

    /**
     * 获取树形结构
     * @return
     */
    @GetMapping("/queryTree")
    public R<IndicatorInfoTreeVo> queryTree(@RequestParam Long bizType) {
        IndicatorInfoTreeVo treeVo = iBizIndicatorInfoService.queryTree(bizType);
        return R.ok(treeVo);
    }

    /**
     * 导出指标信息列表
     */
    @Log(title = "指标信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizIndicatorInfoBo bo, HttpServletResponse response) {
        List<BizIndicatorInfoVo> list = iBizIndicatorInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "指标信息", BizIndicatorInfoVo.class, response);
    }

    /**
     * 获取指标信息详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<BizIndicatorInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizIndicatorInfoService.queryById(id));
    }

    /**
     * 新增指标信息
     */
    @Log(title = "指标信息", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizIndicatorInfoBo bo) {
        return toAjax(iBizIndicatorInfoService.insertByBo(bo));
    }

    /**
     * 修改指标信息
     */
    @Log(title = "指标信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizIndicatorInfoBo bo) {
        return toAjax(iBizIndicatorInfoService.updateByBo(bo));
    }

    /**
     * 删除指标信息
     *
     * @param ids 主键串
     */
    @Log(title = "指标信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizIndicatorInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
