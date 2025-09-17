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
 * 模型遴选数据(前）业务对象 nee_selection_model_inof_before
 *
 * @author ruoyi
 * @date 2025-09-03
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeSelectionModelInofBeforeBo extends BaseEntity {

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
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelName;

    /**
     * 提交单位
     */
    @NotBlank(message = "提交单位不能为空", groups = { AddGroup.class, EditGroup.class })
    private String subUnit;

    /**
     * 提交部门
     */
    @NotBlank(message = "提交部门不能为空", groups = { AddGroup.class, EditGroup.class })
    private String subDept;

    /**
     * 关键词
     */
    @NotBlank(message = "关键词不能为空", groups = { AddGroup.class, EditGroup.class })
    private String keyWords;

    /**
     * 相似度
     */
    @NotBlank(message = "相似度不能为空", groups = { AddGroup.class, EditGroup.class })
    private String similarity;

    /**
     * 反馈分数
     */
    @NotBlank(message = "反馈分数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double feedbackScore;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date subTime;

    /**
     * 模型id
     */
    @NotNull(message = "模型id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long modelId;

    /**
     * 技术分类  java\python\c\c++
     */
    @NotBlank(message = "技术分类")
    private String techniqueClass;
    /**
     * 所属领域  H、L、K、HJJ
     */
    @NotBlank(message = "所属领域")
    private String belongingField;

    /**
     * 需求名称
     */
    @NotBlank(message = "需求名称")
    private String demandName;

    /**
     * 关键词
     */
    @NotBlank(message = "关键词")
    private String demandKeyWords;

    /**
     * 需求描述文本
     */
    @NotBlank(message = "需求描述文本")
    private String demandDescribeText;

    /**
     * 任务场景
     */
    private Long taskScene;
    /**
     * 任务方向
     */
    private Long taskDirection;

    /**
     * 综合检索提问
     */
    private String question;
}
