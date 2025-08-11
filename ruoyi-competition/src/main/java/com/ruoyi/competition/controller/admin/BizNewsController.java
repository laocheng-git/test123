package com.ruoyi.competition.controller.admin;

import cn.hutool.core.bean.BeanUtil;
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
import com.ruoyi.competition.domain.bo.BizNewsBo;
import com.ruoyi.competition.domain.bo.BizNewsInvalidBo;
import com.ruoyi.competition.domain.bo.BizNewsReqBo;
import com.ruoyi.competition.domain.vo.BizNewsVo;
import com.ruoyi.competition.service.IBizNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理————————赛事新闻
 *
 * @author ruoyi
 * @date 2025-07-30
 */
@Tag(name = "后台管理 —— 赛事新闻Controller", description = "后台管理 —— 赛事新闻管理")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/bizNews")
public class BizNewsController extends BaseController {

    private final IBizNewsService iBizNewsService;

    /**
     * 查询赛事新闻列表
     */
    @Operation(summary = "查询赛事新闻列表")
    // @SaCheckPermission("competition:bizNews:list")
    @PostMapping("/list")
    public TableDataInfo<BizNewsVo> list(@RequestBody BizNewsReqBo reqBo, PageQuery pageQuery) {
        BizNewsBo bo = new BizNewsBo();
        BeanUtil.copyProperties(reqBo, bo);
        return iBizNewsService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出赛事新闻列表
     */
    // @SaCheckPermission("competition:bizNews:export")
    @Log(title = "赛事新闻", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizNewsBo bo, HttpServletResponse response) {
        List<BizNewsVo> list = iBizNewsService.queryList(bo);
        ExcelUtil.exportExcel(list, "赛事新闻", BizNewsVo.class, response);
    }

    /**
     * 获取赛事新闻详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:bizNews:query")
    @GetMapping("/{id}")
    public R<BizNewsVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizNewsService.queryById(id));
    }

    /**
     * 新增赛事新闻
     */
    // @SaCheckPermission("competition:bizNews:add")
    @Log(title = "赛事新闻", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizNewsBo bo) {
        return toAjax(iBizNewsService.insertByBo(bo));
    }

    /**
     * 修改赛事新闻
     */
    // @SaCheckPermission("competition:bizNews:edit")
    @Log(title = "赛事新闻", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizNewsBo bo) {
        return toAjax(iBizNewsService.updateByBo(bo));
    }


    /**
     * 作废赛事新闻
     * @param bo
     * @return
     */
    // @SaCheckPermission("competition:bizNews:invalid")
    @Log(title = "作废赛事新闻", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/invalid")
    public R<Void> invalid(@Validated(EditGroup.class) @RequestBody BizNewsInvalidBo bo) {
        return toAjax(iBizNewsService.invalid(bo));
    }

    /**
     * 删除赛事新闻
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:bizNews:remove")
    @Log(title = "赛事新闻", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizNewsService.deleteWithValidByIds(Arrays.asList(ids), true));
    }

    /**
     * 重新发布新闻
     */
    @Log(title = "重新发布新闻", businessType = BusinessType.UPDATE)
    @PostMapping("/rePublish")
    public R<Void> rePublish(@Validated(AddGroup.class) @RequestBody BizNewsBo bo) {
        bo.setId(null);
        return toAjax(iBizNewsService.insertByBo(bo));
    }
}
