package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 参赛报名业务对象 biz_competition_apply
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionApplyBo extends BaseEntity {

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
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 用户类型 0个人 1团队
     */
    @NotNull(message = "用户类型 0个人 1团队不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userType;

    /**
     * 申请人ID
     */
    private Long applyUserId;
    /**
     * 赛事ID
     */
    private Long competitionId;
    /**
     * 审核人ID
     */
    private Long approvalUserId;
    /**
     * 申请时间
     */
    private Date applyTime;
    /**
     * 审核状态
     */
    private Long approvalStatus;
    /**
     * 审核意见
     */
    private String approvalOpinion;

    /**
     * 参赛资料
     */
    private String informationFileUrl;
}
