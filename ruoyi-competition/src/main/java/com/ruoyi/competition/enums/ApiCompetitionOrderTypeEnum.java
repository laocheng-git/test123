package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@AllArgsConstructor
@Getter
public enum ApiCompetitionOrderTypeEnum {

    PUBLISH_TIME(1L, "发布时间"),
    HOT(2L, "热门");

    private final Long code;
    private final String desc;
}

