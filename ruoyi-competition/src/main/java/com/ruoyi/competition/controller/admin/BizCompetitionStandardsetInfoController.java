package com.ruoyi.competition.controller.admin;

import java.util.List;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import com.ruoyi.competition.domain.vo.BizCompetitionDatasetInfoVo;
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
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.competition.domain.vo.BizCompetitionStandardsetInfoVo;
import com.ruoyi.competition.domain.bo.BizCompetitionStandardsetInfoBo;
import com.ruoyi.competition.service.IBizCompetitionStandardsetInfoService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 赛事标准集维护
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionStandardsetInfo")
public class BizCompetitionStandardsetInfoController extends BaseController {

    private final IBizCompetitionStandardsetInfoService iBizCompetitionStandardsetInfoService;

    /**
     * 查询赛事标准集维护列表
     */
    // @SaCheckPermission("competition:competitionStandardsetInfo:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionStandardsetInfoVo> list(BizCompetitionStandardsetInfoBo bo, PageQuery pageQuery) {
        return iBizCompetitionStandardsetInfoService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事标准集维护列表
     */
    // @SaCheckPermission("competition:competitionStandardsetInfo:export")
    @Log(title = "赛事标准集维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionStandardsetInfoBo bo, HttpServletResponse response) {
        List<BizCompetitionStandardsetInfoVo> list = iBizCompetitionStandardsetInfoService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事标准集维护", BizCompetitionStandardsetInfoVo.class, response);
    }

    /**
     * 获取赛事标准集维护详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionStandardsetInfo:query")
    @GetMapping("/{id}")
    public R<BizCompetitionStandardsetInfoVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionStandardsetInfoService.queryById(id));
    }

    /**
     * 新增赛事标准集维护
     */
    // @SaCheckPermission("competition:competitionStandardsetInfo:add")
    @Log(title = "赛事标准集维护", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionStandardsetInfoBo bo) {
        return toAjax(iBizCompetitionStandardsetInfoService.insertByBo(bo));
    }

    /**
     * 修改赛事标准集维护
     */
    // @SaCheckPermission("competition:competitionStandardsetInfo:edit")
    @Log(title = "赛事标准集维护", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionStandardsetInfoBo bo) {
        return toAjax(iBizCompetitionStandardsetInfoService.updateByBo(bo));
    }

    /**
     * 删除赛事标准集维护
     *
     * @param id 主键串
     */
    // @SaCheckPermission("competition:competitionStandardsetInfo:remove")
    @Log(title = "赛事标准集维护", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long id) {
        BizCompetitionStandardsetInfoVo standardsetInfoVo = iBizCompetitionStandardsetInfoService.queryById(id);
        if (standardsetInfoVo == null) {
            throw new RuntimeException("赛事标准集不存在");
        }

        Long useFlag = standardsetInfoVo.getUseFlag();
        if (useFlag == 1L) {
            throw new RuntimeException("赛事数据集正在应用中，不允许删除");
        }
        return toAjax(iBizCompetitionStandardsetInfoService.deleteWithValidByIds(Arrays.asList(id), true));
    }


    /**
     * 应用
     */
    @Log(title = "赛事数据集维护", businessType = BusinessType.UPDATE)
    @PostMapping("/apply")
    public R<Void> apply(@RequestParam Long id) {
        return toAjax(iBizCompetitionStandardsetInfoService.apply(id));
    }
}
