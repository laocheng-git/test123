package com.ruoyi.competition.domain.vo;

import com.ruoyi.common.core.domain.entity.SysUser;
import lombok.Data;

import java.util.List;

@Data
public class TeamInfoVO {

    /**
     * 报名团队信息
     */
    private BizCompetitionTeamVo bizCompetitionTeamVo;

    /**
     * 团队成员信息
     */
    private List<SysUser> teamMemberList;
}
