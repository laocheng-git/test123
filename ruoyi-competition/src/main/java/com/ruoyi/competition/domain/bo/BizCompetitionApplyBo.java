package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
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
     * 业务ID
     */
    @NotNull(message = "业务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizId;

    /**
     * 业务类型 0个人 1团队
     */
    @NotNull(message = "业务类型 0个人 1团队不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 申请时间
     */
    @NotNull(message = "申请时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date applyTime;

    /**
     * 审核人员ID
     */
    @NotNull(message = "审核人员ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long approvalUserId;

    /**
     * 审核状态
     */
    @NotNull(message = "审核状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long approvalStatus;
    /**
     * 审核时间
     */
    private Date approvalTime;
    /**
     * 审核意见
     */
//    @NotBlank(message = "审核意见不能为空", groups = { AddGroup.class, EditGroup.class })
    private String approvalOpinion;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 队长ID
     */
    @NotNull(message = "队长ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long leaderId;

    /**
     * 队员USER_ID拼接字符串
     */
    @NotBlank(message = "队员USER_ID拼接字符串不能为空", groups = { AddGroup.class, EditGroup.class })
    private String teamMember;

    /**
     * 业务名称
     */
    @NotBlank(message = "业务名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String bizName;

    /**
     * 赛事名称
     */
    @NotBlank(message = "赛事名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionName;

    /**
     * 赛事类型
     */
    @NotNull(message = "赛事类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionTypeId;

    /**
     * 赛事相关基础信息JSON
     */
    @NotBlank(message = "赛事相关基础信息JSON不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionJson;

    /**
     * 报名资料ID
     */
    @NotNull(message = "报名资料ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long applyFileId;

    /**
     * 报名资料名称
     */
    @NotBlank(message = "报名资料名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String applyFileName;

    /**
     * 报名资料ossURL
     */
    @NotBlank(message = "报名资料ossURL不能为空", groups = { AddGroup.class, EditGroup.class })
    private String applyFileUrl;

    /**
     * 报名成员信息JSON
     */
    @NotBlank(message = "报名成员信息JSON不能为空", groups = { AddGroup.class, EditGroup.class })
    private String applyMemberJson;

    /**
     * 赛事创建人员ID
     */
    private Long competitionCreateId;

    /**
     * 申请人员ID
     */
    private Long applyUserId;
}
