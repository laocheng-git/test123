package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 需求开发者信息(前)业务对象 nee_developer_info_before
 *
 * @author ruoyi
 * @date 2025-09-03
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeDeveloperInfoBeforeBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String developName;

    /**
     * 单位
     */
    @NotBlank(message = "单位不能为空", groups = { AddGroup.class, EditGroup.class })
    private String developUnit;

    /**
     * 部门
     */
    @NotBlank(message = "部门不能为空", groups = { AddGroup.class, EditGroup.class })
    private String developDepartment;

    /**
     * 能力评分
     */
    @NotBlank(message = "能力评分不能为空", groups = { AddGroup.class, EditGroup.class })
    private Double abilityEvaluation;

    /**
     * 联系方式
     */
    @NotBlank(message = "联系方式不能为空", groups = { AddGroup.class, EditGroup.class })
    private String contactInformation;

    /**
     * 性别
     */
    @NotBlank(message = "性别不能为空", groups = { AddGroup.class, EditGroup.class })
    private String developSex;

    /**
     * 技能专长
     */
    @NotBlank(message = "技能专长不能为空", groups = { AddGroup.class, EditGroup.class })
    private String skillExpertise;

    /**
     * 领域专长
     */
    @NotBlank(message = "领域专长不能为空", groups = { AddGroup.class, EditGroup.class })
    private String domainExpertise;

    /**
     * 开发者id
     */
    @NotNull(message = "开发者id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long developId;

    /**
     * 需求id
     */
    @NotNull(message = "需求id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long demandId;

    /**
     * 综合检索提问
     */
    private String question;


}
