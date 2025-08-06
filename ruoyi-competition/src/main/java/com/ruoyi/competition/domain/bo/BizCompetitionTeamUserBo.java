package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 参赛队伍成员业务对象 biz_competition_team_user
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionTeamUserBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 团队ID
     */
    @NotNull(message = "团队ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long teamId;

    /**
     * 团队名称
     */
    @NotBlank(message = "团队名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String teamName;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 用户名称
     */
    @NotBlank(message = "用户名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String userName;

    /**
     * 是否队长 0否 1是
     */
    @NotNull(message = "是否队长 0否 1是不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long leader;


}
