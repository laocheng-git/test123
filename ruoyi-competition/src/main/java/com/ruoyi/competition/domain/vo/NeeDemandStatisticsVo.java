package com.ruoyi.competition.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Accessors(chain = true)
public class NeeDemandStatisticsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总需求数量
     * */
    private Long totalDemandQuantity;

    /**
     *新妍需求数量
     * */
    private Long newDemandQuantity;

    /**
     *迭代需求数量
     * */
    private Long iterativeDemandQuantity;

    /**
     *赛事需求数量
     * */
    private Long matchDemandQuantity;

    /**
     *需求数量
     * */
    private List<NeeDemandQuantityVo> demandQuantityList;

    /**
     *需求领域
     * */
    private List<NeeDemandQuantityVo> demandFieldList;

    /**
     *需求技术
     * */
    private List<NeeDemandQuantityVo> demandTechnologyList;

    /**
     *需求状态
     * */
    private List<NeeDemandQuantityVo> demandStateList;



}
