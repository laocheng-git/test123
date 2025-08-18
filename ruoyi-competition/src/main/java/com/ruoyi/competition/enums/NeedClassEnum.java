package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author czz
 */

@AllArgsConstructor
@Getter
public enum NeedClassEnum {
    NEW("xy", "新研需求"),
    ITERATIVE("dd", "迭代需求"),
    MATCH("ss", "赛事需求");

    private final String code;
    private final String desc;
}
