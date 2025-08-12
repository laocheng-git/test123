package com.ruoyi.competition.domain.bo;

import lombok.Data;

@Data
public class CompetitionModelReqBo {

    /**
     * 参赛队伍/参赛人
     */
    private String bizName;

    /**
     * 赛事名称
     */
    private String competitionName;

    /**
     * 赛事模式 0个人，1队伍
     */
    private Long bizType;

    /**
     * 赛事类型ID
     */
    private Long typeId;
}
