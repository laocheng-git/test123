package com.ruoyi.competition.service;

public interface ICompetitionSynStatusService {

    /**
     * 同步赛事状态
     */
    void synStatus();

    /**
     * 同步赛事状态
     */
    void synStatusById(Long competitionId);


//    void autoPublishResult(Long competitionId);
}
