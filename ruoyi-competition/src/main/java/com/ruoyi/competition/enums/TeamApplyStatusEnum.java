package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TeamApplyStatusEnum {

    WAIT(0L, "待审核"),
    PASS(1L, "审核通过"),
    NOT_PASS(2L, "审核未通过");

    private final Long code;
    private final String msg;
}
