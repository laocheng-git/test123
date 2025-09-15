package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 指标信息业务对象 biz_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-15
 */

@Data
public class IndicatorInfoReqBo {


    /**
     * 业务类型 0 反馈评价 1 开发者遴选
     */
    @NotNull(message = "业务类型不能为空")
    private Long bizType;

    /**
     * 节点级别
     */
    private Long nodeLevel;

    /**
     * 节点名称
     */
    private String nodeName;

    /**
     * 父节点
     */
    private Long nodeParent;


}
