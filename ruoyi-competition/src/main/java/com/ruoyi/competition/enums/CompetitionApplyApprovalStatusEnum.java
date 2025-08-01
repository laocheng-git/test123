package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赛事报名审核状态
 * @author zhangyd
 */
@Getter
@AllArgsConstructor
public enum CompetitionApplyApprovalStatusEnum {
    WAIT(0L, "待审核"),
    PASS(1L, "审核通过"),
    NOT_PASS(2L, "审核未通过");

    private final Long code;
    private final String msg;
}
