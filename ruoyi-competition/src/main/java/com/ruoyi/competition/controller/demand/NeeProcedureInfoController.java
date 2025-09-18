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
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.bo.NeeProcedureInfoBo;
import com.ruoyi.competition.domain.vo.NeeDemandStatisticsVo;
import com.ruoyi.competition.domain.vo.NeeProcedureInfoVo;
import com.ruoyi.competition.service.INeeProcedureInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 需求流程审批
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/procedureInfo")
public class NeeProcedureInfoController extends BaseController {

    private final INeeProcedureInfoService iNeeProcedureInfoService;

    /**
     * 查询需求列表（分页）
     */
//    @SaCheckPermission("demand:procedureInfo:list")
    @GetMapping("/list")
    public TableDataInfo<NeeProcedureInfoVo> list(NeeProcedureInfoBo bo, PageQuery pageQuery) {
        return iNeeProcedureInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 需求提报（全部--按热度排序）
     */
//    @SaCheckPermission("demand:procedureInfo:list")
    @GetMapping("/allDemandList")
    public TableDataInfo<NeeProcedureInfoVo> allDemandList(NeeProcedureInfoBo bo, PageQuery pageQuery) {
        return iNeeProcedureInfoService.allDemandList(bo, pageQuery);
    }

    /**
     * 需求整合下发列表
     */
    @GetMapping("/demandIntegrationList")
    public R<List<NeeProcedureInfoVo>> demandIntegrationList(NeeProcedureInfoBo bo) {
        return R.ok(iNeeProcedureInfoService.demandIntegrationList(bo));
    }

    /**
     * 需求任务管理列表
     */
//    @SaCheckPermission("demand:procedureInfo:list")
    @GetMapping("/demandTaskList")
    public R<List<NeeProcedureInfoVo>> demandTaskList(NeeProcedureInfoBo bo) {
        return R.ok(iNeeProcedureInfoService.demandTaskList(bo));
    }

    /**
     * 获取整合需求流程状态
     */
    @GetMapping("/getIntegrateDemandState/{ids}")
    public R<Long> getIntegrateDemandState(@NotNull(message = "整合需求id不能为空") @PathVariable List<Long> ids) {
        return R.ok(iNeeProcedureInfoService.getIntegrateDemandState(ids));
    }
    /**
     * 导出需求列表
     */
//    @SaCheckPermission("demand:procedureInfo:export")
    @Log(title = "需求流程审批", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeProcedureInfoBo bo, HttpServletResponse response) {
        List<NeeProcedureInfoVo> list = iNeeProcedureInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求流程审批", NeeProcedureInfoVo.class, response);
    }

    /**
     * 需求整合查询需求列表
     */
//    @SaCheckPermission("demand:procedureInfo:list")
    @GetMapping("/integrateDemandList")
    public R<List<NeeProcedureInfoVo>> integrateDemandList(@Validated NeeProcedureInfoBo bo) {
        return R.ok(iNeeProcedureInfoService.integrateDemandList(bo));
    }

    /**
     * 获取需求流程审批详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("demand:procedureInfo:query")
    @GetMapping("/{id}")
    public R<NeeProcedureInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeProcedureInfoService.queryById(id));
    }

    /**
     * 新增需求流程审批
     */
//    @SaCheckPermission("demand:procedureInfo:add")
    @Log(title = "需求流程审批", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Long> add(@Validated(AddGroup.class) @RequestBody NeeProcedureInfoBo bo) {
        Long id = iNeeProcedureInfoService.insertByBo(bo);
        if(id != null){
            return R.ok(id);
        }
        return R.fail("新增需求流程信息失败。");
    }

    /**
     * 需求整合+模型遴选
     */
//    @SaCheckPermission("demand:procedureInfo:add")
    @Log(title = "需求整合+模型遴选", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/demandIntegration")
    public R<Void> demandIntegration(@RequestBody NeeProcedureInfoBo bo) {
        return toAjax(iNeeProcedureInfoService.demandIntegration(bo));
    }

    /**
     * 需求下发
     */
//    @SaCheckPermission("demand:procedureInfo:add")
    @Log(title = "需求下发", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/demandDistribution")
    public R<Void> demandDistribution(@RequestBody NeeProcedureInfoBo bo) {
        return toAjax(iNeeProcedureInfoService.demandDistribution(bo));
    }

    /**
     * 需求迭代
     */
//    @SaCheckPermission("demand:procedureInfo:add")
    @Log(title = "需求迭代", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
        @PostMapping("/demandIterate")
    public R<Void> demandIterate(@RequestBody NeeProcedureInfoBo bo) {
        return toAjax(iNeeProcedureInfoService.demandIterate(bo));
    }

    /**
     * 撤销需求
     */
//    @SaCheckPermission("demand:procedureInfo:add")
    @Log(title = "撤销需求", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/cancelDemand/{id}")
    public R<Void> cancelDemand(@NotNull @PathVariable Long id) {
        return toAjax(iNeeProcedureInfoService.cancelDemand(id));
    }

    /**
     * 修改需求流程审批
     */
//    @SaCheckPermission("demand:procedureInfo:edit")
    @Log(title = "需求流程审批", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/updateDemandState/{codeType}")
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeProcedureInfoBo bo, @PathVariable String codeType) {
        return toAjax(iNeeProcedureInfoService.updateByBo(bo, codeType));
    }

    /**
     * 批量审批
     */
//    @SaCheckPermission("demand:procedureInfo:edit")
    @Log(title = "批量审批", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/batchApproval")
    public R<Void> batchApproval(@Validated(EditGroup.class) @RequestBody List<NeeProcedureInfoBo> boList) {
        return toAjax(iNeeProcedureInfoService.batchApproval(boList));
    }

    /**
     * 删除需求流程审批
     * @param ids 主键串
     */
//    @SaCheckPermission("demand:procedureInfo:remove")
    @Log(title = "需求流程审批", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeProcedureInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 需求统计
     */
    @GetMapping("/DemandStatistics")
    public R<NeeDemandStatisticsVo> DemandStatistics(NeeProcedureInfoBo bo) {
        return R.ok(iNeeProcedureInfoService.DemandStatistics(bo));
    }
}
