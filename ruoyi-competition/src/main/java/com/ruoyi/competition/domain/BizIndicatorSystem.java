package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 指标体系对象 biz_indicator_system
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_indicator_system")
public class BizIndicatorSystem extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 体系名称
     */
    private String name;
    /**
     * 模型领域
     */
    private String modelField;
    /**
     * 备注
     */
    private String remark;
    /**
     * 求和方法
     */
    private Long sumMethod;
    /**
     * 状态 0未使用 1使用中
     */
    private Long status;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 版本号
     */
    private Long version;
    /**
     * 指标体系业务类型
     */
    private Long bizType;
}
