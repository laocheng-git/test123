package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AutoScoreTaskStatusEnums {
    WAIT_PROCESS(0L, "待处理"),
    RUNNING(1L, "运行中"),
    SUCCESS(2L, "成功"),
    FAIL(-1L, "失败");

    // 0 待处理 1 成功 -1 失败

    private final Long code;
    private final String value;
}
