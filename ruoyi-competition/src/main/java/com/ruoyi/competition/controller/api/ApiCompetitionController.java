package com.ruoyi.competition.controller.api;

import cn.hutool.http.HttpUtil;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.PageQuery;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.DoubleUtils;
import com.ruoyi.common.utils.JsonUtils;
import com.ruoyi.competition.domain.BizCompetitionModel;
import com.ruoyi.competition.domain.bo.api.ApiCompetiontionReqBo;
import com.ruoyi.competition.domain.vo.*;
import com.ruoyi.competition.enums.AntiCheatCallBackStatusEnum;
import com.ruoyi.competition.enums.AntiCheatLevelEnum;
import com.ruoyi.competition.enums.AntiCheatTaskStatusEnum;
import com.ruoyi.competition.enums.AutoScoreTaskStatusEnums;
import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.IBizCompetitionInfoService;
import com.ruoyi.competition.service.IBizCompetitionModelService;
import com.ruoyi.competition.service.IBizCompetitionResultService;
import com.ruoyi.competition.service.IBizCompetitionTeamService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
    private final IBizCompetitionModelService bizCompetitionModelService;

    private final ApplicationEventPublisher eventPublisher;
    @Value("${antiCheat.downReportUrl}")
    private String downloadReportUrl;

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


    /**
     * 反作弊作业 对比作业
     * @param req
     * @return
     */
    @PostMapping("/antiCheat/callBackUrl")
    public R<Void> antiCheatCallBack(@RequestBody AntiCheatTaskCallBackReq req) {
        String callBackData = JsonUtils.toJsonString(req);
        log.info("反作弊回调结果 antiCheatCallBack>>>>>>>>>> {}", callBackData);

        // 成功
        if (AntiCheatCallBackStatusEnum.SUCCEEDED.getCode().equals(req.getStatus())) {
            String job_id = req.getJob_id();
            BizCompetitionModelVo modelVo = bizCompetitionModelService.queryByAntiCheatJobId(job_id);
            if (modelVo == null) {
                log.error(" {}模型信息不存在", job_id);
                return R.warn("模型信息不存在");
            }
            AntiCheatTaskCallBackReq.AntiCheatTaskCallBackResult results = req.getResults();
            String decision = results.getDecision();
            if (AntiCheatLevelEnum.CLEAN.getCode().equals( decision)) {
                log.info("作业无抄袭嫌疑，作业id: {}", modelVo.getId());
            } else if (AntiCheatLevelEnum.SUSPICIOUS.getCode().equals(decision)) {
                log.warn("作业有疑似抄袭嫌疑，作业id: {}", modelVo.getId());
            } else if (AntiCheatLevelEnum.PLAGIARIZED.getCode().equals(decision)) {
                log.error("作业有高度抄袭嫌疑，作业id: {}", modelVo.getId());
            }

            if (AntiCheatLevelEnum.CLEAN.getCode().equals( decision) || AntiCheatLevelEnum.SUSPICIOUS.getCode().equals(decision)) {
                BizCompetitionModel model = new BizCompetitionModel();
                model.setId(modelVo.getId());
                model.setAntiCheatStatus(AntiCheatTaskStatusEnum.SUCCESS.getCode());
                model.setAntiCheatCallback(callBackData);
                bizCompetitionModelService.updateById( model);

                bizCompetitionModelService.autoScore(modelVo);


                // 将数据从incoming 赋值到 copor文件夹中一份
                bizCompetitionModelService.copyCheatSourceCode(modelVo);

            } else if (AntiCheatLevelEnum.PLAGIARIZED.getCode().equals(decision)) {

                String reportUrl = downloadReportUrl.replace("{jobId}", job_id);
                BizCompetitionModel model = new BizCompetitionModel();
                model.setId(modelVo.getId());
                model.setScore(0D);
                model.setAntiCheatStatus(AntiCheatTaskStatusEnum.FAIL.getCode());
                model.setAntiCheatCallback(callBackData);
                model.setAutoScoreRemark("提交的作品存在作弊嫌疑，详情查看反作弊<a href='"+reportUrl+"'>检查报告</a>");
                bizCompetitionModelService.updateById( model);
            }
        }
        // 失败
        else if (AntiCheatCallBackStatusEnum.FAILED.getCode().equals(req.getStatus())) {
            String error = req.getError();
            log.error(" {} 反作弊回调结果 {}", req.getJob_id(), error);
            String job_id = req.getJob_id();
            BizCompetitionModelVo modelVo = bizCompetitionModelService.queryByAntiCheatJobId(job_id);
            BizCompetitionModel model = new BizCompetitionModel();
            model.setId(modelVo.getId());
            model.setScore(0D);
            model.setAntiCheatStatus(AntiCheatTaskStatusEnum.FAIL.getCode());
            model.setAntiCheatCallback(callBackData);
            model.setAutoScoreRemark(error);
            bizCompetitionModelService.updateById( model);
        }
        return R.ok();
    }



    /**
     * 回调接口 无权限验证
     * @param taskRespVo
     * @return
     */
    @PostMapping("/score/callBackUrl")
    public R<Void> scoreCallBackUrl(@RequestBody AutoScoreGetTaskCallBackRespVo taskRespVo) {
        log.info("scoreCallBackUrl>>>>>>>>>> {}", JsonUtils.toJsonString(taskRespVo) );

        if (taskRespVo.getOk()) {
            String task_id = taskRespVo.getMeta().getTask_id();
            BizCompetitionModelVo modelVo = bizCompetitionModelService.selectByTaskId(task_id);
            if (modelVo == null) {
                log.error(" {}模型信息不存在", task_id);
            } else {
                Boolean ok = taskRespVo.getData().getResult().getOk();
                if (ok) {
                    AutoScoreGetTaskCallBackRespVo.Summary summary = taskRespVo.getData().getResult().getResult().getSummary();
                    Double score = summary.getScore();
                    BizCompetitionModel model = new BizCompetitionModel();
                    model.setId(modelVo.getId());
                    model.setScore(DoubleUtils.formatTwoDecimal(score*100));
                    model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.SUCCESS.getCode());
                    model.setAutoScoreRemark("回调 自动评分任务成功");
                    model.setAutoScoreCallback(JsonUtils.toJsonString(taskRespVo));
                    bizCompetitionModelService.updateById(model);
                } else {
                    BizCompetitionModel model = new BizCompetitionModel();
                    model.setId(modelVo.getId());
                    model.setScore(0D);
                    model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.FAIL.getCode());
                    model.setAutoScoreCallback(JsonUtils.toJsonString(taskRespVo));
                    model.setAutoScoreRemark("回调 自动评分任务失败");
                    bizCompetitionModelService.updateById(model);
                }
            }

        } else {
            String task_id = taskRespVo.getMeta().getTask_id();
            BizCompetitionModelVo modelVo = bizCompetitionModelService.selectByTaskId(task_id);
            if (modelVo == null) {
                log.error(" {}模型信息不存在", task_id);
            }
            BizCompetitionModel model = new BizCompetitionModel();
            model.setId(modelVo.getId());
            model.setScore(0D);
            model.setAutoScoreTaskStatus(AutoScoreTaskStatusEnums.FAIL.getCode());
            model.setAutoScoreCallback(JsonUtils.toJsonString(taskRespVo));
            model.setAutoScoreRemark("回调 自动评分任务失败");
            bizCompetitionModelService.updateById(model);
        }
        return R.ok();
    }
}
