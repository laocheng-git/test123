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
     * 业务ID 人员ID/团队ID
     */
    @NotNull(message = "业务ID 人员ID/团队ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizId;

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
     * 比赛类型 0个人 1团队
     */
    @NotNull(message = "比赛类型 0个人 1团队不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitTime;

    /**
     * 比赛成绩
     */
    @NotNull(message = "比赛成绩不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double score;

    /**
     * 模型编码
     */
    @NotBlank(message = "模型编码不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelCode;

    /**
     * 模型运行ID
     */
    @NotNull(message = "模型运行ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long runFileId;

    /**
     * 模型运行文件名称
     */
    @NotBlank(message = "模型运行文件名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String runFileName;

    /**
     * 模型源代码ID
     */
    @NotNull(message = "模型源代码ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long sourceFileId;

    /**
     * 模型源代码名称
     */
    @NotBlank(message = "模型源代码名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String sourceFileName;

    /**
     * 业务名称
     */
    @NotBlank(message = "业务名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String bizName;

    /**
     * 赛事信息JSON存储
     */
    @NotBlank(message = "赛事信息JSON存储不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionJson;

    /**
     * 赛事名称
     */
    @NotBlank(message = "赛事名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionName;

    /**
     * 赛事类型ID
     */
    @NotNull(message = "赛事类型ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionTypeId;


    /**
     * 赛事创建人ID
     */
    private Long competitionApplyUserId;

    /**
     * 模型作品链接
     */
    @NotBlank(message = "模型作品链接不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelFileUrl;

    /**
     * 模型作品用户名
     */
    @NotBlank(message = "模型作品用户名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelFileUserName;

    /**
     * 模型作品密码
     */
    @NotBlank(message = "模型作品密码不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelFilePassword;

    /**
     * 模型作品备注
     */
    private String modelFileRemark;
    /**
     * 反作弊状态
     */
    @NotNull(message = "反作弊状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long antiCheatStatus;

    /**
     * 反作弊请求参数
     */
    @NotBlank(message = "反作弊请求参数不能为空", groups = { AddGroup.class, EditGroup.class })
    private String antiCheatReq;

    /**
     * 反作弊请求返回
     */
    @NotBlank(message = "反作弊请求返回不能为空", groups = { AddGroup.class, EditGroup.class })
    private String antiCheatResp;

    /**
     * 反作弊回调
     */
    @NotBlank(message = "反作弊回调不能为空", groups = { AddGroup.class, EditGroup.class })
    private String antiCheatCallback;

    /**
     * 反作弊任务ID
     */
    @NotBlank(message = "反作弊任务ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private String antiCheatJobId;


}
