package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum NewsStatusEnum {

    // 0 发布中 1 已作废
    RELEASE(0L, "发布中"),
    INVALID(1L, "已作废");

    private final Long code;
    private final String msg;
}
