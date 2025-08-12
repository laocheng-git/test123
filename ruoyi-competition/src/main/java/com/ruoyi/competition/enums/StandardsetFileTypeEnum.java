package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum StandardsetFileTypeEnum {

    CSV(".csv","CSV"),
    JSON(".json","JSON"),
    ZIP(".zip","ZIP");

    private final String code;
    private final String value;

    public static String getValueByCode(String code) {
        for (StandardsetFileTypeEnum value : StandardsetFileTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getValue();
            }
        }
        return null;
    }
}
