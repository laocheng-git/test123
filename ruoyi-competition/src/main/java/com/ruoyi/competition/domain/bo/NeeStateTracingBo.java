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
 * 需求状态追踪业务对象 nee_state_tracing
 *
 * @author ruoyi
 * @date 2025-08-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeStateTracingBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 需求id
     */
    @NotNull(message = "需求id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long demandId;

    /**
     * 用户id
     */
    @NotNull(message = "用户id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 需求状态
     */
    @NotBlank(message = "需求状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String demandState;

    /**
     * 操作意见
     */
    @NotBlank(message = "操作意见不能为空", groups = { AddGroup.class, EditGroup.class })
    private String operationalOpinion;

    /**
     * 操作人
     */
    @NotBlank(message = "操作人不能为空", groups = { AddGroup.class, EditGroup.class })
    private String operationalBy;

    /**
     * 操作时间
     */
    @NotNull(message = "操作时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date operationalDatetime;


}
