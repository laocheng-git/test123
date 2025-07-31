package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 参赛队伍申请信息业务对象 biz_competition_team_apply
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionTeamApplyBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 团队ID
     */
    @NotBlank(message = "团队ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private String teamId;

    /**
     * 申请人ID
     */
    @NotNull(message = "申请人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 状态 0待审核 1通过 2驳回
     */
    @NotNull(message = "状态 0待审核 1通过 2驳回不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long status;

    /**
     * 申请时间
     */
    @NotNull(message = "申请时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date applyTime;

    /**
     * 审核状态
     */
    @NotNull(message = "审核状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long applyStatus;

    /**
     * 申请人ID
     */
    @NotNull(message = "申请人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long applyUserId;


}
