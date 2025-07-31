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
 * 赛事状态追踪业务对象 biz_competition_status_log
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionStatusLogBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 状态ID
     */
    @NotNull(message = "状态ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long statusId;

    /**
     * 状态名称
     */
    @NotBlank(message = "状态名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String statusName;

    /**
     * 操作人ID
     */
    @NotNull(message = "操作人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long operateUserId;

    /**
     * 操作人名称
     */
    @NotBlank(message = "操作人名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String operateUserName;

    /**
     * 操作时间
     */
    @NotNull(message = "操作时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date operateTime;

    /**
     * 审核结果
     */
    @NotBlank(message = "审核结果不能为空", groups = { AddGroup.class, EditGroup.class })
    private String auditResult;

    /**
     * 审核意见
     */
    @NotBlank(message = "审核意见不能为空", groups = { AddGroup.class, EditGroup.class })
    private String auditOpinion;


}
