package com.ruoyi.competition.jobs;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.competition.domain.BizIndicatorSystem;
import com.ruoyi.competition.domain.NeeSelectionModelInofBefore;
import com.ruoyi.competition.enums.IndicatorSystemBizTypeEnum;
import com.ruoyi.competition.enums.IndicatorSystemStatusEnum;
import com.ruoyi.competition.mapper.BizIndicatorSystemItemMapper;
import com.ruoyi.competition.mapper.BizIndicatorSystemMapper;
import com.ruoyi.competition.mapper.NeeSelectionModelInofBeforeMapper;
import com.ruoyi.competition.service.IBizModelFeedbackEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模型计算分数任务
 */
@RequiredArgsConstructor
@Slf4j
@Component
public class ModelCalcScoreJob {

    private final IBizModelFeedbackEvaluationService modelFeedbackEvaluationService;
    private final NeeSelectionModelInofBeforeMapper neeSelectionModelInofBeforeMapper;
    private final BizIndicatorSystemMapper bizIndicatorSystemMapper;
    private final BizIndicatorSystemItemMapper bizIndicatorSystemItemMapper;

    @Scheduled(cron = "0 */10 * * * ?")
    public void calcScore() {
        log.info("开始执行模型反馈评价的计算分数任务");

        List<NeeSelectionModelInofBefore> modelList = neeSelectionModelInofBeforeMapper.selectList();
        if (CollectionUtil.isEmpty(modelList)) {
            log.info("没有模型需要计算分数");
            return;
        }

        LambdaQueryWrapper<BizIndicatorSystem> lqw = new LambdaQueryWrapper<BizIndicatorSystem>();
        lqw.eq(BizIndicatorSystem::getStatus, IndicatorSystemStatusEnum.APPLYING.getCode());
        lqw.eq(BizIndicatorSystem::getBizType, IndicatorSystemBizTypeEnum.FEEDBACK_EVALUATION.getCode());
        lqw.last("limit 1");
        BizIndicatorSystem bizIndicatorSystem = bizIndicatorSystemMapper.selectOne(lqw);
        if (bizIndicatorSystem == null) {
            log.info("没有正在申请中的开发者遴选指标");
            return;
        }

        // 根据领域进行分组
        Map<String, List<NeeSelectionModelInofBefore>> collect = modelList.stream().collect(Collectors.groupingBy(NeeSelectionModelInofBefore::getBelongingField));

    }
}
