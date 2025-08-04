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
import com.ruoyi.competition.domain.vo.BizCommentCollectVo;
import com.ruoyi.competition.domain.bo.BizCommentCollectBo;
import com.ruoyi.competition.service.IBizCommentCollectService;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 评论收藏
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/commentCollect")
public class BizCommentCollectController extends BaseController {

    private final IBizCommentCollectService iBizCommentCollectService;

    /**
     * 查询评论收藏列表
     */
    // @SaCheckPermission("competition:commentCollect:list")
    @GetMapping("/list")
    public TableDataInfo<BizCommentCollectVo> list(BizCommentCollectBo bo, PageQuery pageQuery) {
        return iBizCommentCollectService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出评论收藏列表
     */
    // @SaCheckPermission("competition:commentCollect:export")
    @Log(title = "评论收藏", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCommentCollectBo bo, HttpServletResponse response) {
        List<BizCommentCollectVo> list = iBizCommentCollectService.queryList(bo);
        ExcelUtil.exportExcel(list, "评论收藏", BizCommentCollectVo.class, response);
    }

    /**
     * 获取评论收藏详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:commentCollect:query")
    @GetMapping("/{id}")
    public R<BizCommentCollectVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCommentCollectService.queryById(id));
    }

    /**
     * 新增评论收藏
     */
    // @SaCheckPermission("competition:commentCollect:add")
    @Log(title = "评论收藏", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCommentCollectBo bo) {
        return toAjax(iBizCommentCollectService.insertByBo(bo));
    }

    /**
     * 修改评论收藏
     */
    // @SaCheckPermission("competition:commentCollect:edit")
    @Log(title = "评论收藏", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCommentCollectBo bo) {
        return toAjax(iBizCommentCollectService.updateByBo(bo));
    }

    /**
     * 删除评论收藏
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:commentCollect:remove")
    @Log(title = "评论收藏", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCommentCollectService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
