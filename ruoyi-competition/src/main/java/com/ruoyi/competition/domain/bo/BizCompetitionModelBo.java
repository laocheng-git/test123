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
 * 模型业务对象 biz_comment_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionModelBo extends BaseEntity {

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
     * 团队ID
     */
    @NotNull(message = "团队ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long teamId;

    /**
     * 模型运行文件
     */
    @NotBlank(message = "模型运行文件不能为空", groups = { AddGroup.class, EditGroup.class })
    private String runFileUrl;

    /**
     * 模型源代码文件
     */
    @NotBlank(message = "模型源代码文件不能为空", groups = { AddGroup.class, EditGroup.class })
    private String sourceFileUrl;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 比赛类型 0个人 1团队
     */
    @NotNull(message = "比赛类型 0个人 1团队不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userType;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitTime;

    /**
     * 比赛成绩
     */
    @NotNull(message = "比赛成绩不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long score;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 个人名称
     */
    private String userName;
    /**
     * 团队名称
     */
    private String teamName;
}
