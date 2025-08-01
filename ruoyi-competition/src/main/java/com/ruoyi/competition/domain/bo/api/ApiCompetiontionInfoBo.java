package com.ruoyi.competition.domain.bo.api;

import lombok.Data;

@Data
public class ApiCompetiontionInfoBo {

    /**
     * 赛事类型ID
     */
    private Long typeId;

    /**
     * 赛事模式ID
     */
    private Long modelTypeId;

    /**
     * 阶段
     */
    private Long status;

    /**
     * 发布范围ID
     */
    private Long publishScopeId;

    /**
     * 排序 0 热门  1发布时间
     */
    private Long orderType=1L;

}
