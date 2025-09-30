package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AntiCheatLevelEnum {

    /**
     * clean	相似度较低，无抄袭嫌疑
     * suspicious	相似度中等，存在抄袭嫌疑
     * plagiarized	相似度很高，高度怀疑抄袭
     */

    CLEAN("clean", "相似度较低，无抄袭嫌疑"),
    SUSPICIOUS("suspicious", "相似度中等，存在抄袭嫌疑"),
    PLAGIARIZED("plagiarized", "相似度很高，高度怀疑抄袭");

    private final String code;
    private final String value;
}
