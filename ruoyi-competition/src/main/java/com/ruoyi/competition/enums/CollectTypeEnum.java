package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CollectTypeEnum {

    // 0 赛事 1 社区评论
    COMPETITION(0L, "赛事"),
    COMMENT(1L, "社区评论");

    private final Long code;
    private final String value;
}
