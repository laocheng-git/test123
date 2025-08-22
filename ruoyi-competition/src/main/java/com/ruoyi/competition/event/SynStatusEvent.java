package com.ruoyi.competition.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class SynStatusEvent extends ApplicationEvent {

    private Long competitionId;

    public SynStatusEvent(Object source) {
        super(source);
    }

    public SynStatusEvent(Object source, Long competitionId) {
        super(source);
        this.competitionId = competitionId;
    }
}
