package com.ruoyi.competition.domain.bo;

import lombok.Data;

/**
 * @author zhangyd
 */
@Data
public class BizNewsReqBo {

    /**
     * 新闻名称
     */
    private String newsName;


    /**
     * 所属赛事ID
     */
    private Long belongCompetitionId;


    /**
     * 状态 1发布中 0已废弃
     */
    private Long status;
}
