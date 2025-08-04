package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum CompetitionModelTypeEnum {

    // 0 个人 1团队
    PERSONAL(0L, "个人"),
    TEAM(1L, "团队");

    private final  Long code;
    private final  String msg;
}
