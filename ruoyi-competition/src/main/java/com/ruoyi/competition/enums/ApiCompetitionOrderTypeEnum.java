package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@AllArgsConstructor
@Getter
public enum ApiCompetitionOrderTypeEnum {

    PUBLISH_TIME(0L, "发布时间"),
    HOT(1L, "热门");

    private final Long code;
    private final String desc;
}

