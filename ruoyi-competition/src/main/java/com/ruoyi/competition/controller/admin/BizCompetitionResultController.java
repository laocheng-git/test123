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
import com.ruoyi.competition.controller.domain.bo.BizCompetitionResultBo;
import com.ruoyi.competition.controller.domain.vo.BizCompetitionResultVo;
import com.ruoyi.competition.controller.service.IBizCompetitionResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理—————赛事公布结果
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionResult")
public class BizCompetitionResultController extends BaseController {

    private final IBizCompetitionResultService iBizCompetitionResultService;

    /**
     * 查询赛事公布结果列表
     */
   //  @SaCheckPermission("competition:competitionResult:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionResultVo> list(BizCompetitionResultBo bo, PageQuery pageQuery) {
        return iBizCompetitionResultService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事公布结果列表
     */
   //  @SaCheckPermission("competition:competitionResult:export")
    @Log(title = "赛事公布结果", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionResultBo bo, HttpServletResponse response) {
        List<BizCompetitionResultVo> list = iBizCompetitionResultService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事公布结果", BizCompetitionResultVo.class, response);
    }

    /**
     * 获取赛事公布结果详细信息
     *
     * @param id 主键
     */
   //  @SaCheckPermission("competition:competitionResult:query")
    @GetMapping("/{id}")
    public R<BizCompetitionResultVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionResultService.queryById(id));
    }

    /**
     * 新增赛事公布结果
     */
   //  @SaCheckPermission("competition:competitionResult:add")
    @Log(title = "赛事公布结果", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionResultBo bo) {
        return toAjax(iBizCompetitionResultService.insertByBo(bo));
    }

    /**
     * 修改赛事公布结果
     */
   //  @SaCheckPermission("competition:competitionResult:edit")
    @Log(title = "赛事公布结果", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionResultBo bo) {
        return toAjax(iBizCompetitionResultService.updateByBo(bo));
    }

    /**
     * 删除赛事公布结果
     *
     * @param ids 主键串
     */
   //  @SaCheckPermission("competition:competitionResult:remove")
    @Log(title = "赛事公布结果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionResultService.deleteWithValidByIds(Arrays.asList(ids), true));
    }


    /**
     * 获取结果
     */
    @GetMapping("/getResult/{competitionId}")
    public R<List<BizCompetitionResultVo>> getResultList(@PathVariable Long competitionId) {
        return R.ok(iBizCompetitionResultService.getResultList(competitionId));
    }
}
