package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum IndicatorClassEnum {
    // 1 模型质量  2 模型贡献度  3 模型逼真度
    MODEL_QUALITY(1L,"模型质量"),
    MODEL_CONTRIBUTION(2L,"模型贡献度"),
    MODEL_FIDELITY(3L,"模型逼真度");

    private final  Long code;
    private final  String msg;
}
