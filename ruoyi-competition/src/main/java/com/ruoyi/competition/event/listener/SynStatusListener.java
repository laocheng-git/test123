package com.ruoyi.competition.event.listener;

import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * @author zhangyd
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class SynStatusListener {

    private final ICompetitionSynStatusService competitionSynStatusService;

    @EventListener
    public void handleSynStatusEvent(SynStatusEvent event) {

        log.info("监听到SynStatusEvent事件 >>>>>>> ");
        Long competitionId = event.getCompetitionId();
        if (competitionId == null) {
            competitionSynStatusService.synStatus();
        } else {
            competitionSynStatusService.synStatusById(event.getCompetitionId());
        }
    }
}
