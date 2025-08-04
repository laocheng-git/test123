package com.ruoyi.competition.controller.admin;

import java.util.List;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import com.ruoyi.competition.domain.vo.BizCompetitionPersonalModelVo;
import com.ruoyi.competition.domain.vo.BizCompetitionTeamModelVo;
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
import com.ruoyi.competition.domain.vo.BizCompetitionModelVo;
import com.ruoyi.competition.domain.bo.BizCompetitionModelBo;
import com.ruoyi.competition.service.IBizCompetitionModelService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 模型作品
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/CompetitionModel")
public class BizCompetitionModelController extends BaseController {

    private final IBizCompetitionModelService iBizCompetitionModelService;

    /**
     * 查询模型列表
     */
    // @SaCheckPermission("competition:CompetitionModel:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionModelVo> list(BizCompetitionModelBo bo, PageQuery pageQuery) {
        return iBizCompetitionModelService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出模型列表
     */
    // @SaCheckPermission("competition:CompetitionModel:export")
    @Log(title = "模型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionModelBo bo, HttpServletResponse response) {
        List<BizCompetitionModelVo> list = iBizCompetitionModelService.queryList(bo);
        ExcelUtil.exportExcel(list, "模型", BizCompetitionModelVo.class, response);
    }

    /**
     * 获取团队模型详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:CompetitionModel:query")
    @GetMapping("/teamDetail/{id}")
    public R<BizCompetitionTeamModelVo> teamDetail(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionModelService.teamDetail(id));
    }
    /**
     * 获取个人模型详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:CompetitionModel:query")
    @GetMapping("/personal/{id}")
    public R<BizCompetitionPersonalModelVo> personalDetail(@NotNull(message = "主键不能为空")
                                            @PathVariable Long id) {
        return R.ok(iBizCompetitionModelService.personalDetail(id));
    }

    /**
     * 新增模型
     */
    // @SaCheckPermission("competition:CompetitionModel:add")
    @Log(title = "模型", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionModelBo bo) {
        return toAjax(iBizCompetitionModelService.insertByBo(bo));
    }

    /**
     * 修改模型
     */
    // @SaCheckPermission("competition:CompetitionModel:edit")
    @Log(title = "模型", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionModelBo bo) {
        return toAjax(iBizCompetitionModelService.updateByBo(bo));
    }

    /**
     * 删除模型
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:CompetitionModel:remove")
    @Log(title = "模型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionModelService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    // todo: 推送模型
}
