package com.ruoyi.competition.controller.api;

import cn.hutool.http.HttpUtil;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import com.ruoyi.competition.service.IBizCompetitionResultService;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhangyd
 */
@Slf4j
@Tag(name = "用户端接口————赛事Controller", description = "用户端接口————赛事")
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/competition")
public class ApiCompetitionController extends BaseController {

    private final IBizCompetitionInfoService bizCompetitionInfoService;
    private final IBizCompetitionResultService iBizCompetitionResultService;
    private final IBizCompetitionTeamService iBizCompetitionTeamService;

    private final ApplicationEventPublisher eventPublisher;

    /**
     * 赛事列表
     * @param bo
     * @return
     */
    @PostMapping("/list")
    public TableDataInfo<BizCompetitionInfoVo> list(@RequestBody ApiCompetiontionReqBo.CompetiontionInfoBo bo, PageQuery pageQuery) {
        eventPublisher.publishEvent(new SynStatusEvent(this,null));
        return bizCompetitionInfoService.queryApiList(bo, pageQuery);
    }


    /**
     * 赛事详情
     */
    @GetMapping("/detail/{id}")
    public R<BizCompetitionInfoVo> detail(@PathVariable Long id) {
        eventPublisher.publishEvent(new SynStatusEvent(this,id));
        BizCompetitionInfoVo bizCompetitionInfoVo = bizCompetitionInfoService.queryApiDetailById(id);
        bizCompetitionInfoService.view(id);
        return R.ok(bizCompetitionInfoVo);
    }


    /**
     * 团队报名
     * @param bo
     * @return
     */
    @PostMapping("/teamApply")
    public R<Void> teamApply(@RequestBody @Validated ApiCompetiontionReqBo.TeamApplyBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getCompetitionId()));
        return toAjax(bizCompetitionInfoService.teamApply(bo));
    }


    /**
     * 个人报名
     * @param bo
     * @return
     */
    @PostMapping("/personalApply")
    public R<Void> personalApply(@RequestBody @Validated ApiCompetiontionReqBo.PersonalApplyBo bo) {
        eventPublisher.publishEvent(new SynStatusEvent(this,bo.getCompetitionId()));
        return toAjax(bizCompetitionInfoService.personalApply(bo));
    }

    /**
     * 收藏赛事
     * @param bo
     * @return
     */
//    @RepeatSubmit(interval = 5, timeUnit = TimeUnit.SECONDS, message = "请稍后操作")
    @PostMapping("/collect")
    public R<Void> collect(@RequestBody @Validated ApiCompetiontionReqBo.CollectBo bo) {
        return toAjax(bizCompetitionInfoService.collect(bo));
    }

    /**
     * 取消收藏赛事
     * @param bo
     * @return
     */
//    @RepeatSubmit(interval = 5, timeUnit = TimeUnit.SECONDS, message = "请稍后操作")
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

    /**
     * 查看团队结果
     */
    @GetMapping("/getTeamResult/{competitionId}")
    public R<List<BizCompetitionTeamResultVo>> getTeamResult(@PathVariable Long competitionId) {
        return R.ok(iBizCompetitionResultService.getTeamResult(competitionId));
    }


    /**
     * 查看个人结果
     */
    @GetMapping("/getPersonalResult/{competitionId}")
    public R<List<BizCompetitionPersonResultVo>> getPersonalResult(@PathVariable Long competitionId) {
        return R.ok(iBizCompetitionResultService.getPersonalResult(competitionId));
    }

    /**
     * 获取团队详情
     * @param competitionId
     * @param teamId
     * @return
     */
    @GetMapping("/teamDetail/{competitionId}/{teamId}")
    public R<CompetitionTeamDetailVo> getDetailInfo(@PathVariable Long competitionId,
                                                    @PathVariable Long teamId) {
        return R.ok(iBizCompetitionTeamService.getApiDetailInfo(competitionId, teamId));
    }

    /**
     * 获取评分标准
     */
    @GetMapping("/autoScore/scores")
    public R<AutoScoreRespVO.Scorers> autoScoreScores() {
        String result = HttpUtil.get("http://192.168.1.203:13501/scorers");
        AutoScoreRespVO autoScoreRespVO = JsonUtils.parseObject(result, AutoScoreRespVO.class);
        AutoScoreRespVO.Scorers scorers = autoScoreRespVO.getData().getScorers();
        return R.ok(scorers);
    }

    @PostMapping("/score/callBackUrl")
    public R<Void> scoreCallBackUrl(@RequestBody AutoScoreGetTaskRespVo taskRespVo) {
        log.info("scoreCallBackUrl>>>>>>>>>> {}", JsonUtils.toJsonString(taskRespVo) );
        return R.ok();
    }
}
