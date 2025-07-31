package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赛事审核状态
 * @author zhangyd
 */
@Getter
@AllArgsConstructor
public enum CompetitionInfoApprovalStatusEnum {
    // 0 待审核 1 审核通过 2 驳回
    WAIT_FOR_APPROVAL(0L, "待审核"),
    PASS(1L, "审核通过"),
    REJECTED(2L, "驳回"),
    CANCELED(-1L, "废弃");

    private final Long code;
    private final String msg;
}
