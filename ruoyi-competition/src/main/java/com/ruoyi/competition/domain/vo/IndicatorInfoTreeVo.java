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
    /**
     * 备注
     */
    private String remark;

    public List<IndicatorInfoTreeVo> children;
}
