package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 需求文件格式
 * @author zhangyd
 */

@Getter
@AllArgsConstructor
public enum DemandFileTypeEnum {

    DOCX(".docx","DOCX"),
    DOC(".doc","DOC"),
    PDF(".pdf","PDF"),
    ZIP(".zip","ZIP");

    private final String code;
    private final String value;

    public static String getValueByCode(String code) {
        for (DemandFileTypeEnum value : DemandFileTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value.getValue();
            }
        }
        return null;
    }
}
