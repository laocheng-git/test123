package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum NewsStatusEnum {

    // 1 发布中 0 已作废
    RELEASE(1L, "发布中"),
    INVALID(0L, "已作废");

    private final Long code;
    private final String msg;
}
