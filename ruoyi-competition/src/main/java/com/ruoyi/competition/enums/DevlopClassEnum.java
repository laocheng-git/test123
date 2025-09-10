package com.ruoyi.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DevlopClassEnum {
    // 1 技术专长  2 研发效率  3 研发质量 4 技术影响力 5 用户反馈评分
    TECHNICAL_SPECIALITY(1L,"技术专长"),
    DEVELOPMENT_EFFICIENCY(2L,"研发效率"),
    DEVELOPMENT_QUALITY(3L,"研发质量"),
    TECHNICAL_INFLUENCE(4L,"技术影响力"),
    USER_FEEDBACK_SCORE(5L,"用户反馈评分");

    private final  Long code;
    private final  String msg;
}
