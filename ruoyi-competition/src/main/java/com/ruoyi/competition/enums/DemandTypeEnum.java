package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 需求类型
 * @author zhangyd
 */
@Getter
@AllArgsConstructor
public enum DemandTypeEnum {

    // 新妍：xy  迭代：dd   赛事：ss
    XY(1L, "xy", "新妍"),
    DD(2L, "dd", "迭代"),
    SS(3L, "ss", "赛事");
    private final Long code;
    private final String name;
    private final String desc;
}
