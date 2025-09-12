package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赛事状态
 * @author zhangyd
 */
@Getter
@AllArgsConstructor
public enum CompetitionStatusEnum {

    APPROVAL_ING(1L, "审核中"),
    PASS(2L, "审核通过"),
    NOT_PASS(3L, "已驳回"),
    WAIT_FOR_REGISTRATION(4L, "即将报名"),
    REGISTRATION_IN_PROGRESS(5L, "正在报名"),
    REGISTRATION_ENDED(6L, "报名结束"),    // 逻辑计算
    RESULT_PUBLISHED(7L, "已经公示"),        // 逻辑计算
    FINISH(8L, "已结束"),        // 逻辑计算
    CANCELED(-1L, "已取消"),
    INVALID(-2L, "已废弃");

    private final  Long code;
    private final  String msg;
}
