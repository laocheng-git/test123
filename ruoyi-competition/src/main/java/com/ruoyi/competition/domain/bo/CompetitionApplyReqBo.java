package com.ruoyi.competition.domain.bo;

import lombok.Data;

/**
 * @author zhangyd
 */
@Data
public class CompetitionApplyReqBo {

    /**
     * 赛事名称
     */
    private String competitionName;

    /**
     * 业务类型 0个人 1团队
     */
    private Long bizType;

    /**
     * 赛事类型
     */
    private Long competitionTypeId;

    /**
     * 审核状态
     */
    private Long approvalStatus;

    /**
     * 赛事ID
     */
    private Long competitionId;
}
