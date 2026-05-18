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
import com.ruoyi.competition.domain.bo.BizCommentLikeBo;
import com.ruoyi.competition.domain.vo.BizCommentLikeVo;
import com.ruoyi.competition.service.IBizCommentLikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 后台管理—————评论点赞
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/competition/commentLike")
public class BizCommentLikeController extends BaseController {

    private final IBizCommentLikeService iBizCommentLikeService;

    /**
     * 查询评论点赞列表
     */
    // @SaCheckPermission("competition:commentLike:list")
    @GetMapping("/list")
    public TableDataInfo<BizCommentLikeVo> list(BizCommentLikeBo bo, PageQuery pageQuery) {
        //查看评论点赞列表
        return iBizCommentLikeService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出评论点赞列表
     */
    // @SaCheckPermission("competition:commentLike:export")
    @Log(title = "评论点赞", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BizCommentLikeBo bo, HttpServletResponse response) {
        List<BizCommentLikeVo> list = iBizCommentLikeService.queryList(bo);
        ExcelUtil.exportExcel(list, "评论点赞", BizCommentLikeVo.class, response);
    }

    /**
     * 获取评论点赞详细信息
     *
     * @param id 主键
     */
    // @SaCheckPermission("competition:commentLike:query")
    @GetMapping("/{id}")
    public R<BizCommentLikeVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iBizCommentLikeService.queryById(id));
    }

    /**
     * 新增评论点赞
     */
    // @SaCheckPermission("competition:commentLike:add")
    @Log(title = "评论点赞", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody BizCommentLikeBo bo) {
        return toAjax(iBizCommentLikeService.insertByBo(bo));
    }

    /**
     * 修改评论点赞
     */
    // @SaCheckPermission("competition:commentLike:edit")
    @Log(title = "评论点赞", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody BizCommentLikeBo bo) {
        return toAjax(iBizCommentLikeService.updateByBo(bo));
    }

    /**
     * 删除评论点赞
     *
     * @param ids 主键串
     */
    // @SaCheckPermission("competition:commentLike:remove")
    @Log(title = "评论点赞", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return toAjax(iBizCommentLikeService.deleteWithValidByIds(Arrays.asList(ids), true));
    }
}
