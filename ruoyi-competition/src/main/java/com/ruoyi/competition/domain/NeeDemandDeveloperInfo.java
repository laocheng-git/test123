package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 需求开发者信息对象 nee_demand_developer_info
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_developer_info")
public class NeeDemandDeveloperInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 开发者ID
     */
    private Long developId;
    /**
     * 需求ID
     */
    private Long demandId;
    /**
     * 姓名
     */
    private String developName;
    /**
     * 性别
     */
    private String developSex;
    /**
     * 技能专长
     */
    private String skillExpertise;
    /**
     * 领域专长
     */
    private String domainExpertise;
    /**
     * 单位
     */
    private String developUnit;
    /**
     * 部门
     */
    private String developDepartment;
    /**
     * 能力评分
     */
    private Double abilityEvaluation;
    /**
     * 联系方式
     */
    private String contactInformation;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
