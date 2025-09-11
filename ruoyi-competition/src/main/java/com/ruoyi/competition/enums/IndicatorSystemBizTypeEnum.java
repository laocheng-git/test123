package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 指标体系业务类型枚举
 */
@Getter
@AllArgsConstructor
public enum IndicatorSystemBizTypeEnum {
    // 业务类型 0反馈评价 1开发者遴选
    FEEDBACK_EVALUATION(0L,"feedback_evaluation","反馈评价"),
    DEVELOPER_SELECT(1L,"developer_select","开发者遴选");


    private final  Long code;
    private final  String name;
    private final  String msg;

    public static String getNameByCode(Long code) {
        for (IndicatorSystemBizTypeEnum value : IndicatorSystemBizTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getName();
            }
        }
        return null;
    }
}

