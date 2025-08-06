package com.ruoyi.competition.jobs;

import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhangyd
 */
@Slf4j
@Component
public class CompetitionSynStatusJob {

    @Resource
    private ICompetitionSynStatusService competitionSynStatusService;

    @Scheduled(cron = "0 0 1,2 * * ?")
    public void synStatus() {
        competitionSynStatusService.synStatus();
    }
}
