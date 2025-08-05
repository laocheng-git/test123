package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赛事状态
 * @author zhangyd
 */
@Getter
@AllArgsConstructor
public enum CompetitionLogStatusEnum {

    CREATED(0L, "已创建"),
    APPROVAL_ING(1L, "审核中"),
    PASS(2L, "审核通过"),
    NOT_PASS(3L, "审核未通过"),
    WAIT_FOR_REGISTRATION(4L, "即将报名"),
    REGISTRATION_IN_PROGRESS(5L, "正在报名"),
    REGISTRATION_ENDED(6L, "报名结束"),
    RESULT_PUBLISHED(7L, "结果公布"),
    FINISH(8L, "完成"),
    CANCELED(-1L, "赛事取消"),
    INVALID(-1L, "已作废");

    private final  Long code;
    private final  String msg;
}
