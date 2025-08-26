package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum IndicatorSystemStatusEnum {

    // 0 未应用 1 应用中
    NOT_APPLY(0L,"未应用"),
    APPLYING(1L,"应用中");

    private final  Long code;
    private final  String msg;
}
