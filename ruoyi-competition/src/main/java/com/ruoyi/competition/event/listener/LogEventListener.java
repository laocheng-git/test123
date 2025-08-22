package com.ruoyi.competition.event.listener;

import com.ruoyi.competition.event.LogEvent;
import com.ruoyi.competition.service.IBizRemindMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * @author zhangyd
 */
@RequiredArgsConstructor
@Component
public class LogEventListener {

    private final IBizRemindMessageService remindMessageService;

    @EventListener
    public void handleLogEvent(LogEvent event) {
        remindMessageService.addRemind(event.getModuleId(), event.getTitle(), event.getContent(), event.getUserId(), event.getCreateUserName());
    }
}
