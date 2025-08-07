package com.ruoyi.competition.domain.bo;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PersonalHighScoreModelReqBo {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空")
    private Long competitionId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 工作单位
     */
    private String workPlace;
    /**
     * 部门名称
     */
    private String deptName;
}
