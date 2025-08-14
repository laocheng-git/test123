package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@AllArgsConstructor
@Getter
public enum NeedLogStatusEnum {
    //1已创建  2已反馈  3已核对  4已确认  5已审核  6已下发  7开发中  8完成
    ALREADY_CREATE(1L, "已创建"),
    ALREADY_FEEDBACK(2L, "已反馈"),
    ALREADY_CHECK(3L, "已核对"),
    ALREADY_CONFIRM(4L, "已确认"),
    ALREADY_REVIEW(5L, "已审核"),
    ALREADY_ISSUE(6L, "已下发"),
    UNDER_DEVELOPMENT(7L, "开发中"),
    FINISHED(8L, "完成"),
    CANCEL(9L, "取消"),
    FEEDBACK_REJECT(10L, "反馈驳回"),
    AUDIT_REJECT(11L, "审核驳回");

    private final Long code;
    private final String desc;
}
