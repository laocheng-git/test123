package com.ruoyi.competition.controller.demand;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.api.ApiCommentReqBo;
import com.ruoyi.competition.domain.vo.ApiCommunityTreeVo;
import com.ruoyi.competition.service.IBizEcoCommunityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "需求消息评论Controller", description = "需求消息评论")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/demand")
public class NeeInteractionController extends BaseController {

    private final IBizEcoCommunityService ecoCommunityService;

    /**
     * 评论查询列表（分页）
     * @param demandId
     * @return
     */
    @GetMapping("/treeList")
    public TableDataInfo<ApiCommunityTreeVo> treeList(@RequestParam Long demandId, PageQuery pageQuery) {
        return ecoCommunityService.demandTreeList(demandId, pageQuery);
    }

    /**
     * 发表评论
     * @param bo
     * @return
     */
    @PostMapping("/addComment")
    public R<Void> addComment(@RequestBody @Validated ApiCommentReqBo.AddCommentBo bo) {
        return toAjax(ecoCommunityService.addComment(bo));
    }


}
