package com.ruoyi.competition.controller.admin;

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
import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
import com.ruoyi.competition.domain.bo.BizCompetitionDatasetInfoBo;
import com.ruoyi.competition.service.IBizCompetitionDatasetInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 赛事数据集维护
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionDatasetInfo")
public class BizCompetitionDatasetInfoController extends BaseController {

    private final IBizCompetitionDatasetInfoService iBizCompetitionDatasetInfoService;

    /**
     * 查询赛事数据集维护列表
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionDatasetInfoVo> list(BizCompetitionDatasetInfoBo bo, PageQuery pageQuery) {
        return iBizCompetitionDatasetInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事数据集维护列表
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:export")
    @Log(title = "赛事数据集维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionDatasetInfoBo bo, HttpServletResponse response) {
        List<BizCompetitionDatasetInfoVo> list = iBizCompetitionDatasetInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事数据集维护", BizCompetitionDatasetInfoVo.class, response);
    }

    /**
     * 获取赛事数据集维护详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:query")
    @GetMapping("/{id}")
    public R<BizCompetitionDatasetInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionDatasetInfoService.queryById(id));
    }

    /**
     * 新增赛事数据集维护
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:add")
    @Log(title = "赛事数据集维护", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionDatasetInfoBo bo) {
        return toAjax(iBizCompetitionDatasetInfoService.insertByBo(bo));
    }

    /**
     * 修改赛事数据集维护
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:edit")
    @Log(title = "赛事数据集维护", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionDatasetInfoBo bo) {
        return toAjax(iBizCompetitionDatasetInfoService.updateByBo(bo));
    }

    /**
     * 删除赛事数据集维护
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionDatasetInfo:remove")
    @Log(title = "赛事数据集维护", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionDatasetInfoService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
