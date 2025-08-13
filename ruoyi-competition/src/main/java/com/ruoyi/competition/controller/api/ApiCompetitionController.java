package com.ruoyi.competition.controller.api;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.BizCompetitionInfoVo;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @author zhangyd
 */
@Tag(name = "用户端接口————赛事Controller", description = "用户端接口————赛事")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/competition")
public class ApiCompetitionController extends BaseController {

    private final IBizCompetitionInfoService bizCompetitionInfoService;
    private final ICompetitionSynStatusService competitionSynStatusService;

    /**
     * 赛事列表
     * @param bo
     * @return
     */
    @PostMapping("/list")
    public TableDataInfo<BizCompetitionInfoVo> list(@RequestBody ApiCompetiontionReqBo.CompetiontionInfoBo bo, PageQuery pageQuery) {
        competitionSynStatusService.synStatus();
        return bizCompetitionInfoService.queryApiList(bo, pageQuery);
    }


    /**
     * 赛事详情
     */
    @GetMapping("/detail/{id}")
    public R<BizCompetitionInfoVo> detail(@PathVariable Long id) {
        competitionSynStatusService.synStatusById(id);
        return R.ok(bizCompetitionInfoService.queryApiDetailById(id));
    }


    /**
     * 团队报名
     * @param bo
     * @return
     */
    @PostMapping("/teamApply")
    public R<Void> teamApply(@RequestBody @Validated ApiCompetiontionReqBo.TeamApplyBo bo) {
        competitionSynStatusService.synStatusById(bo.getCompetitionId());
        return toAjax(bizCompetitionInfoService.teamApply(bo));
    }


    /**
     * 个人报名
     * @param bo
     * @return
     */
    @PostMapping("/personalApply")
    public R<Void> personalApply(@RequestBody @Validated ApiCompetiontionReqBo.PersonalApplyBo bo) {
        competitionSynStatusService.synStatusById(bo.getCompetitionId());
        return toAjax(bizCompetitionInfoService.personalApply(bo));
    }

    /**
     * 收藏消息
     * @param bo
     * @return
     */
    @PostMapping("/collect")
    public R<Void> collect(@RequestBody @Validated ApiCompetiontionReqBo.CollectBo bo) {
        return toAjax(bizCompetitionInfoService.collect(bo));
    }

    /**
     * 取消收藏消息
     * @param bo
     * @return
     */
    @PostMapping("/cancelCollect")
    public R<Void> cancelCollect(@RequestBody @Validated ApiCompetiontionReqBo.CancelCollectBo bo) {
        return toAjax(bizCompetitionInfoService.cancelCollect(bo));
    }

    /**
     * 埋点处理浏览人数
     * @param id
     * @return
     */
    @PostMapping("/view/{id}")
    public R<Void> view(@PathVariable Long id) {
        return toAjax(bizCompetitionInfoService.view(id));
    }
}
