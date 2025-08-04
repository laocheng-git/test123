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
import com.ruoyi.competition.domain.vo.BizCompetitionCollectVo;
import com.ruoyi.competition.domain.bo.BizCompetitionCollectBo;
import com.ruoyi.competition.service.IBizCompetitionCollectService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 赛事收藏
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/competitionCollect")
public class BizCompetitionCollectController extends BaseController {

    private final IBizCompetitionCollectService iBizCompetitionCollectService;

    /**
     * 查询赛事收藏列表
     */
    // @SaCheckPermission("competition:competitionCollect:list")
    @GetMapping("/list")
    public TableDataInfo<BizCompetitionCollectVo> list(BizCompetitionCollectBo bo, PageQuery pageQuery) {
        return iBizCompetitionCollectService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事收藏列表
     */
    // @SaCheckPermission("competition:competitionCollect:export")
    @Log(title = "赛事收藏", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCompetitionCollectBo bo, HttpServletResponse response) {
        List<BizCompetitionCollectVo> list = iBizCompetitionCollectService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事收藏", BizCompetitionCollectVo.class, response);
    }

    /**
     * 获取赛事收藏详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:competitionCollect:query")
    @GetMapping("/{id}")
    public R<BizCompetitionCollectVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCompetitionCollectService.queryById(id));
    }

    /**
     * 新增赛事收藏
     */
    // @SaCheckPermission("competition:competitionCollect:add")
    @Log(title = "赛事收藏", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCompetitionCollectBo bo) {
        return toAjax(iBizCompetitionCollectService.insertByBo(bo));
    }

    /**
     * 修改赛事收藏
     */
    // @SaCheckPermission("competition:competitionCollect:edit")
    @Log(title = "赛事收藏", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCompetitionCollectBo bo) {
        return toAjax(iBizCompetitionCollectService.updateByBo(bo));
    }

    /**
     * 删除赛事收藏
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:competitionCollect:remove")
    @Log(title = "赛事收藏", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCompetitionCollectService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
