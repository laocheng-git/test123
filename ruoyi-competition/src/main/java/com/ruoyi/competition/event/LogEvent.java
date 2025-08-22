package com.ruoyi.competition.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author zhangyd
 */
@Getter
public class LogEvent extends ApplicationEvent {

    private Long moduleId;
    private String title;
    private String content;
    private Long userId;
    private String createUserName;

    public LogEvent(Object source) {
        super(source);
    }

    public LogEvent(Object source, Long moduleId, String title, String content, Long userId, String createUserName) {
        super(source);
        this.moduleId = moduleId;
        this.title = title;
        this.content = content;
        this.userId = userId;
        this.createUserName = createUserName;
    }


}
