package com.ruoyi.competition.event.listener;

import com.ruoyi.competition.event.SynStatusEvent;
import com.ruoyi.competition.service.ICompetitionSynStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * @author zhangyd
 */
@RequiredArgsConstructor
@Component
public class SynStatusListener {

    private final ICompetitionSynStatusService competitionSynStatusService;

    @EventListener
    public void handleSynStatusEvent(SynStatusEvent event) {
        Long competitionId = event.getCompetitionId();
        if (competitionId == null) {
            competitionSynStatusService.synStatus();
        } else {
            competitionSynStatusService.synStatusById(event.getCompetitionId());
        }
    }
}
