package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 开发者遴选计算分数业务对象 nee_developer_score
 *
 * @author ruoyi
 * @date 2025-09-16
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeDeveloperScoreBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 开发人员ID
     */
    @NotNull(message = "开发人员ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 2级分数
     */
    @NotBlank(message = "2级分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private String level2ScoreJson;

    /**
     * 2_3级分数
     */
    @NotBlank(message = "2_3级分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private String level3ScoreJson;

    /**
     * 系统ID
     */
    @NotNull(message = "系统ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long systemId;

    /**
     * 业务类型
     */
    @NotNull(message = "业务类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 分数
     */
    @NotNull(message = "分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double score;


}
