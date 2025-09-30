package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AntiCheatTaskStatusEnum {

    RUNNING(1L, "运行中"),
    SUCCESS(2L, "成功"),
    FAIL(-1L, "失败");

    private final Long code;
    private final String value;
}
