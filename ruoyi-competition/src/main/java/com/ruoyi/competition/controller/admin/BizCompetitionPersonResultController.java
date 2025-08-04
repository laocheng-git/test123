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
import com.ruoyi.competition.domain.vo.BizCompetitionPersonResultVo;
import com.ruoyi.competition.domain.bo.BizCompetitionPersonResultBo;
import com.ruoyi.competition.service.IBizCompetitionPersonResultService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 赛事个人结果
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionPersonResult")
public class BizCompetitionPersonResultController extends BaseController {

    private final IBizCompetitionPersonResultService iBizCompetitionPersonResultService;

    /**
     * 查询赛事个人结果列表
     */
    // @SaCheckPermission("competition:competitionPersonResult:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionPersonResultVo> list(BizCompetitionPersonResultBo bo, PageQuery pageQuery) {
        return iBizCompetitionPersonResultService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事个人结果列表
     */
    // @SaCheckPermission("competition:competitionPersonResult:export")
    @Log(title = "赛事个人结果", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionPersonResultBo bo, HttpServletResponse response) {
        List<BizCompetitionPersonResultVo> list = iBizCompetitionPersonResultService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事个人结果", BizCompetitionPersonResultVo.class, response);
    }

    /**
     * 获取赛事个人结果详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionPersonResult:query")
    @GetMapping("/{id}")
    public R<BizCompetitionPersonResultVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionPersonResultService.queryById(id));
    }

    /**
     * 新增赛事个人结果
     */
    // @SaCheckPermission("competition:competitionPersonResult:add")
    @Log(title = "赛事个人结果", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionPersonResultBo bo) {
        return toAjax(iBizCompetitionPersonResultService.insertByBo(bo));
    }

    /**
     * 修改赛事个人结果
     */
    // @SaCheckPermission("competition:competitionPersonResult:edit")
    @Log(title = "赛事个人结果", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionPersonResultBo bo) {
        return toAjax(iBizCompetitionPersonResultService.updateByBo(bo));
    }

    /**
     * 删除赛事个人结果
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionPersonResult:remove")
    @Log(title = "赛事个人结果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionPersonResultService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
