package com.ruoyi.competition.controller.demand;

import java.util.List;
import java.util.Arrays;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.NeeDataSetBo;
import com.ruoyi.competition.domain.vo.NeeDataSetVo;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.INeeDataSetService;
import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import cn.dev33.satoken.annotation.SaCheckPermission;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 需求数据集
 *
 * @author ruoyi
 * @date 2025-08-23
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/dataSet")
public class NeeDataSetController extends BaseController {

    private final INeeDataSetService iNeeDataSetService;

    private final ApplicationEventPublisher eventPublisher;
    /**
     * 查询需求数据集列表
     */
//    @SaCheckPermission("system:dataSet:list")
    @GetMapping("/pageList")
    public TableDataInfo<NeeDataSetVo> pageList(NeeDataSetBo bo, PageQuery pageQuery) {
        return iNeeDataSetService.queryPageList(bo, pageQuery);
    }

//    @SaCheckPermission("system:dataSet:list")
    @GetMapping("/list")
    public R<List<NeeDataSetVo>> list(NeeDataSetBo bo) {
        return R.ok(iNeeDataSetService.queryList(bo));
    }

    /**
     * 导出需求数据集列表
     */
//    @SaCheckPermission("system:dataSet:export")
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
//    @SaCheckPermission("system:dataSet:query")
    @GetMapping("/{id}")
    public R<NeeDataSetVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeDataSetService.queryById(id));
    }

    /**
     * 应用
     */
    @Log(title = "需求数据集维护", businessType = BusinessType.UPDATE)
    @PostMapping("/apply")
    public R<Void> apply(@RequestParam Long id) {
        NeeDataSetVo neeDataSetVo = iNeeDataSetService.queryById(id);
        if (neeDataSetVo == null) {
            return R.fail("需求数据集不存在");
        }
        Long demandId = neeDataSetVo.getDemandId();
        eventPublisher.publishEvent(new SynStatusEvent(this,demandId));
        return toAjax(iNeeDataSetService.apply(id));
    }

    /**
     * 新增需求数据集
     */
//    @SaCheckPermission("system:dataSet:add")
    @Log(title = "需求数据集", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeDataSetBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getDemandId()));
        NeeDataSetBo datasetInfoBo = new NeeDataSetBo();
        BeanUtil.copyProperties(bo, datasetInfoBo);
        return toAjax(iNeeDataSetService.insertByBo(bo));
    }

    /**
     * 修改需求数据集
     */
//    @SaCheckPermission("system:dataSet:edit")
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
//    @SaCheckPermission("system:dataSet:remove")
    @Log(title = "需求数据集", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeDataSetService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
