package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum CompetitionDataSetBizTypeEnum {


    // 0 赛事
    COMPETITION(0L,"赛事"),
    NEED(1L, "需求");

    private final  Long code;
    private final  String desc;

}
