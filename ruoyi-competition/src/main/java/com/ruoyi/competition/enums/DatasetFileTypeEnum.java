package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum DatasetFileTypeEnum {

    JSON(".json","JSON"),
    CSV(".csv","CSV"),
    ZIP(".zip","ZIP");

    private final String code;
    private final String value;

    public static String getValueByCode(String code) {
        for (DatasetFileTypeEnum value : DatasetFileTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getValue();
            }
        }
        return null;
    }
}
