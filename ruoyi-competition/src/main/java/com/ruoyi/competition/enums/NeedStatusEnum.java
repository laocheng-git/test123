package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@AllArgsConstructor
@Getter
public enum NeedStatusEnum {
    // 待反馈01   待核对02   待确认03   待审批04   待下发05   开发中06   已完成10  撤销需求11  反馈驳回12   审核驳回13
    WAIT_FEEDBACK(1L, "待反馈"),
    WAIT_CHECK(2L, "待核对"),
    WAIT_CONFIRM(3L, "待确认"),
    WAIT_APPROVE(4L, "待审批"),
    WAIT_ISSUE(5L, "待下发"),
    DEVELOPING(6L, "开发中"),
    COMPLETED(10L, "已完成"),
    CANCEL_NEED(11L, "撤销需求"),//取消
    MANAGER_REJECT(12L, "反馈驳回"),
    AUDIT_REJECT(13L, "审核驳回");

    private final Long code;
    private final String desc;
}
