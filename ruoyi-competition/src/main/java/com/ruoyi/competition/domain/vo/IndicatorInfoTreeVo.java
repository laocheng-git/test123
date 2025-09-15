package com.ruoyi.competition.domain.vo;

import lombok.Data;

import java.util.List;

@Data
public class IndicatorInfoTreeVo {

    private Long bizType;
    private Long id;
    private Long nodeLevel;
    private String nodeName;
    private Long nodeParent;

    public List<IndicatorInfoTreeVo> children;
}
