package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EcoBizTypeEnum {

    // 0赛事
    COMPETITION(0L, "赛事");

    private final  Long code;
    private final  String desc;

}
