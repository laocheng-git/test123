package com.ruoyi.competition.jobs;

import com.ruoyi.competition.service.ICompetitionSynStatusService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class CompetitionSynStatusJob {

    @Resource
    private ICompetitionSynStatusService competitionSynStatusService;


    public void synStatus() {
        competitionSynStatusService.synStatus();
    }
}
