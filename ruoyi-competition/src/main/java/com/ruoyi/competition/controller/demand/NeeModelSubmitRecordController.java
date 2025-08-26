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
import com.ruoyi.competition.domain.vo.NeeModelSubmitRecordVo;
import com.ruoyi.competition.domain.bo.NeeModelSubmitRecordBo;
import com.ruoyi.competition.service.INeeModelSubmitRecordService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 需求模型提交记录
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/demand/modelSubmitRecord")
public class NeeModelSubmitRecordController extends BaseController {

    private final INeeModelSubmitRecordService iNeeModelSubmitRecordService;

    /**
     * 查询需求模型提交记录列表
     */
//    @SaCheckPermission("demand:modelSubmitRecord:list")
    @GetMapping("/list")
    public TableDataInfo<NeeModelSubmitRecordVo> list(NeeModelSubmitRecordBo bo, PageQuery pageQuery) {
        return iNeeModelSubmitRecordService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出需求模型提交记录列表
     */
//    @SaCheckPermission("demand:modelSubmitRecord:export")
    @Log(title = "需求模型提交记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(NeeModelSubmitRecordBo bo, HttpServletResponse response) {
        List<NeeModelSubmitRecordVo> list = iNeeModelSubmitRecordService.queryList(bo);
        ExcelUtil.exportExcel(list, "需求模型提交记录", NeeModelSubmitRecordVo.class, response);
    }

    /**
     * 获取需求模型提交记录详细信息
     *
     * @param id 主键
     */
//    @SaCheckPermission("demand:modelSubmitRecord:query")
    @GetMapping("/{id}")
    public R<NeeModelSubmitRecordVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iNeeModelSubmitRecordService.queryById(id));
    }

    /**
     * 新增需求模型提交记录
     */
//    @SaCheckPermission("demand:modelSubmitRecord:add")
    @Log(title = "需求模型提交记录", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody NeeModelSubmitRecordBo bo) {
        return toAjax(iNeeModelSubmitRecordService.insertByBo(bo));
    }

    /**
     * 修改需求模型提交记录
     */
//    @SaCheckPermission("demand:modelSubmitRecord:edit")
    @Log(title = "需求模型提交记录", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody NeeModelSubmitRecordBo bo) {
        return toAjax(iNeeModelSubmitRecordService.updateByBo(bo));
    }

    /**
     * 删除需求模型提交记录
     *
     * @param ids 主键串
     */
//    @SaCheckPermission("demand:modelSubmitRecord:remove")
    @Log(title = "需求模型提交记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iNeeModelSubmitRecordService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
