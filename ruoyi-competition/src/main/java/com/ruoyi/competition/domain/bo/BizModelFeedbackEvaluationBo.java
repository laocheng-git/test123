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
 * 模型反馈评价业务对象 biz_model_feedback_evaluation
 *
 * @author ruoyi
 * @date 2025-08-26
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizModelFeedbackEvaluationBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 体系名称
     */
    @NotBlank(message = "体系名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 指标体系ID
     */
    private Long systemId;

    /**
     * 模型领域
     */
    @NotNull(message = "模型领域不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelField;

    /**
     * 技术分类
     */
    @NotNull(message = "技术分类不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long techClass;

    /**
     * 备注
     */
//    @NotBlank(message = "备注不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;

    /**
     * 注册时间
     */
    @NotNull(message = "注册时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date registTime;

    /**
     * 提交人USER_ID
     */
    @NotNull(message = "提交人USER_ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long submitUserId;

    /**
     * 提交人名称
     */
    @NotBlank(message = "提交人名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String submitUserName;

    /**
     * 工作单位
     */
    @NotBlank(message = "工作单位不能为空", groups = { AddGroup.class, EditGroup.class })
    private String workPlace;

    /**
     * 联系电话
     */
    @NotBlank(message = "联系电话不能为空", groups = { AddGroup.class, EditGroup.class })
    private String phone;

    /**
     * 分数
     */
//    @NotNull(message = "分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double score;

    /**
     * 计算明细JSON
     */
//    @NotBlank(message = "计算明细JSON不能为空", groups = { AddGroup.class, EditGroup.class })
    private String scoreJson;

    /**
     * 部门
     */
//    @NotBlank(message = "部门不能为空", groups = { AddGroup.class, EditGroup.class })
    private String deptName;

    /**
     * 校正分数
     */
//    @NotNull(message = "校正分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double checkScore;


}
