package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赛事状态
 */
@Getter
@AllArgsConstructor
public enum CompetitionLogStatusEnum {

    // 0 已创建 1 审核中 2 审核通过 3 即将报名 4 正在报名 5 报名结束 6 结果公布 -1 赛事取消
    CREATED(0L, "已创建"),
    APPROVAL_ING(1L, "审核中"),
    APPROVED(2L, "审核通过"),
    WAIT_FOR_REGISTRATION(3L, "即将报名"),
    REGISTRATION_IN_PROGRESS(4L, "正在报名"),
    REGISTRATION_ENDED(5L, "报名结束"),
    RESULT_PUBLISHED(6L, "结果公布"),
    CANCELED(-1L, "赛事取消");

    private final  Long code;
    private final  String msg;
}
