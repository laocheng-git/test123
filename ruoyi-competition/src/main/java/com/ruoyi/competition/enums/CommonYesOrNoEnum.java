package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zhangyd
 */

@AllArgsConstructor
@Getter
public enum CommonYesOrNoEnum {


    YES(1L, "是"),
    NO(0L, "否");

    private final  Long code;
    private final  String msg;
}
