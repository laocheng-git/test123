package com.ruoyi.competition.controller.api;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.ApiCommentReqBo;
import com.ruoyi.competition.domain.bo.BizEcoCommunityBo;
import com.ruoyi.competition.domain.vo.ApiCommunityTreeVo;
import com.ruoyi.competition.service.IBizEcoCommunityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "消息评论Controller", description = "消息评论")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/competition")
public class ApiCommentController extends BaseController {

    private final IBizEcoCommunityService ecoCommunityService;

    /**
     * 评论查询列表（分页）
     * @param competitionId
     * @return
     */
    @GetMapping("/treeList")
    public TableDataInfo<ApiCommunityTreeVo> treeList(@RequestParam Long competitionId, PageQuery pageQuery) {
        return ecoCommunityService.treeList(competitionId, pageQuery);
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

    /**
     * 收藏消息
     * @param bo
     * @return
     */
    @PostMapping("/collectComment")
    public R<Void> collectComment(@RequestBody @Validated ApiCommentReqBo.CollectCommentBo bo) {
        return toAjax(ecoCommunityService.collectComment(bo));
    }

    /**
     * 取消收藏消息
     * @param bo
     * @return
     */
    @PostMapping("/cancelCollectComment")
    public R<Void> cancelCollectComment(@RequestBody @Validated ApiCommentReqBo.CollectCommentBo bo) {
        return toAjax(ecoCommunityService.cancelCollectComment(bo));
    }

    /**
     * 点赞消息
     * @param bo
     * @return
     */
    @PostMapping("/likeComment")
    public R<Void> likeComment(@RequestBody @Validated ApiCommentReqBo.LikeCommentBo bo) {
        return toAjax(ecoCommunityService.likeComment(bo));
    }

    /**
     * 取消点赞消息
     * @param bo
     * @return
     */
    @PostMapping("/cancelLikeComment")
    public R<Void> cancelLikeComment(@RequestBody @Validated ApiCommentReqBo.LikeCommentBo bo) {
        return toAjax(ecoCommunityService.cancelLikeComment(bo));
    }
}
