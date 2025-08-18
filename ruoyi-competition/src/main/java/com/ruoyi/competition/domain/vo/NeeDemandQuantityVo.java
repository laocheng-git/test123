package com.ruoyi.competition.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
public class NeeDemandQuantityVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 需求日期
     * */
    private Date demandDate;

    /**
     * 所属领域
     * */
    private String belongingField;

    /**
     * 技术分类
     * */
    private String techniqueClass;

    /**
     * 需求流程状态
     * */
    private Long demandCheckState;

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

}
