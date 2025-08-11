package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum PublishScopeEnum {
    GK(0L, "GK"),
    JM(1L, "JM"),
    MM(2L, "MM");


    private final  Long code;
    private final  String desc;
}
