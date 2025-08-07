package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TeamHighScoreModelReqBo {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long competitionId;

    /**
     * 团队名称
     */
    private String teamName;
}
