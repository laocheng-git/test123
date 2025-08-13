package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 参赛队伍业务对象 biz_competition_team
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionTeamBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 团队名称
     */
    @NotBlank(message = "团队名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String teamName;

    /**
     * 团队描述
     */
    @NotBlank(message = "团队描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String teamDesc;

    /**
     * 领导userId
     */
    @NotNull(message = "领导userId不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long leaderUserId;

    /**
     * 队长名称
     */
    @NotBlank(message = "队长名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String leaderUserName;

    /**
     * 团队人数
     */
    @NotNull(message = "团队人数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long teamNum;


}
