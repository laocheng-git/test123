package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EcoBizTypeEnum {

    // 0 赛事-评论
    COMPETITION_COMMENT(0L, "赛事-评论"),
    // 1需求
    DEMAND(1L, "需求");

    private final  Long code;
    private final  String desc;

}
