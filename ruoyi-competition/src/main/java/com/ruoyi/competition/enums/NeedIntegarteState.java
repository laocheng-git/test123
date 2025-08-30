package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@AllArgsConstructor
@Getter
public enum NeedIntegarteState {

    NON_INTEGRATED(0L, "非整合需求"),
    INTEGRATED(1L, "被整合需求"),
    INTEGRATION(2L, "整合需求");

    private final Long code;
    private final String desc;
}
