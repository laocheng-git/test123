package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AntiCheatCallBackStatusEnum {

    // succeeded 成功， failed 失败
    SUCCEEDED("succeeded", "成功"),
    FAILED("failed", "失败");

    private final String code;
    private final String value;
}
