package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 需求开发者信息(前)对象 nee_developer_info_before
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_developer_info_before")
public class NeeDeveloperInfoBefore extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 姓名
     */
    private String developName;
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
    /**
     * 性别
     */
    private String developSex;
    private Long sex;
    /**
     * 技能专长
     */
    private String skillExpertise;
    /**
     * 领域专长
     */
    private String domainExpertise;
    /**
     * 开发者id
     */
    private Long developId;
    /**
     * 需求id
     */
    private Long demandId;

    /**
     * 出生日期
     */
    private Date birthDate;
    private String nickName;
}
