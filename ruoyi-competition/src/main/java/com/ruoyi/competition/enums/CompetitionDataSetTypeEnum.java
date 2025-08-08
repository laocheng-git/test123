package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum CompetitionDataSetTypeEnum {


    // 0 数据集 1标准集
    DATASET(0L, "数据集"),
    STANDARD(1L, "标准集");

    private final  Long code;
    private final  String desc;
}
