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
import com.ruoyi.competition.domain.vo.BizEcoCommunityVo;
import com.ruoyi.competition.domain.bo.BizEcoCommunityBo;
import com.ruoyi.competition.service.IBizEcoCommunityService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 生态社区
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/ecoCommunity")
public class BizEcoCommunityController extends BaseController {

    private final IBizEcoCommunityService iBizEcoCommunityService;

    /**
     * 查询生态社区列表
     */
    // @SaCheckPermission("competition:ecoCommunity:list")
    @GetMapping("/list")
    public TableDataInfo<BizEcoCommunityVo> list(BizEcoCommunityBo bo, PageQuery pageQuery) {
        return iBizEcoCommunityService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出生态社区列表
     */
    // @SaCheckPermission("competition:ecoCommunity:export")
    @Log(title = "生态社区", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizEcoCommunityBo bo, HttpServletResponse response) {
        List<BizEcoCommunityVo> list = iBizEcoCommunityService.queryList(bo);
        ExcelUtil.exportExcel(list, "生态社区", BizEcoCommunityVo.class, response);
    }

    /**
     * 获取生态社区详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:ecoCommunity:query")
    @GetMapping("/{id}")
    public R<BizEcoCommunityVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizEcoCommunityService.queryById(id));
    }

    /**
     * 新增生态社区
     */
    // @SaCheckPermission("competition:ecoCommunity:add")
    @Log(title = "生态社区", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizEcoCommunityBo bo) {
        return toAjax(iBizEcoCommunityService.insertByBo(bo));
    }

    /**
     * 修改生态社区
     */
    // @SaCheckPermission("competition:ecoCommunity:edit")
    @Log(title = "生态社区", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizEcoCommunityBo bo) {
        return toAjax(iBizEcoCommunityService.updateByBo(bo));
    }

    /**
     * 删除生态社区
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:ecoCommunity:remove")
    @Log(title = "生态社区", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizEcoCommunityService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
