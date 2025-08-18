package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息模块
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum CompetitionRemindModuleEnum {
    // 0 个人中心-队伍信息， 1 赛事信息
    PERSONAL_TEAM_INFO(0L, "个人中心-队伍信息"),
    COMPETITION_INFO(1L, "赛事信息");

    private final Long code;
    private final String message;

    public static String getMessageByCode(Long code) {
        for (CompetitionRemindModuleEnum value : CompetitionRemindModuleEnum.values()) {
            if (value.code.equals(code)) {
                return value.message;
            }
        }
        return null;
    }
}
