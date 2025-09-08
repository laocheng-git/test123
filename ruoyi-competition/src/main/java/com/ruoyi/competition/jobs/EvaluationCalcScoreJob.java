package com.ruoyi.competition.jobs;

import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
public class EvaluationCalcScoreJob {

    @Resource
    private IBizModelFeedbackEvaluationService modelFeedbackEvaluationService;

    @Scheduled(cron = "0 10/0 * * * ?")
    public void calcScore() {
        log.info("开始执行模型反馈评价的计算分数任务");
        modelFeedbackEvaluationService.autoCalcScore();
    }
}
