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
    DATASET(0L, "competition-dataset","赛事——数据集"),
    STANDARD(1L, "competition-standardset","赛事——标准集"),
    // 10需求数据集  11需求标准集
    DEMANDDATASET(10L, "demand-dataset","需求——数据集"),
    DEMANDSTANDARD(11L, "demand-standardset","需求——标准集");

    private final  Long code;
    private final String name;
    private final  String desc;


    public static CompetitionDataSetTypeEnum getByCode(Long code) {
        for (CompetitionDataSetTypeEnum value : CompetitionDataSetTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    public static String getNameByCode(Long code) {
        for (CompetitionDataSetTypeEnum value : CompetitionDataSetTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getName();
            }
        }
        return null;
    }
}
