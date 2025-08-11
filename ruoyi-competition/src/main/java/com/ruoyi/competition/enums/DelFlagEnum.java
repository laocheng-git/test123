package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum DelFlagEnum {

    // 0 未删除 1 已删除
    NORMAL(0L, "未删除"),
    DELETED(2L, "已删除");

    private final Long code;
    private final String msg;
}
