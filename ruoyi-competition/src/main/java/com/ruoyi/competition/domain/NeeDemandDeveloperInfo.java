package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求开发者信息对象 nee_demand_developer_info
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_demand_developer_info")
public class NeeDemandDeveloperInfo extends BaseEntity {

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
    private String abilityEvaluation;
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
