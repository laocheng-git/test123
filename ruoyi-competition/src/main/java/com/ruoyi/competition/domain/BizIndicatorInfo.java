package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 指标信息对象 biz_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_indicator_info")
public class BizIndicatorInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 业务类型 0 反馈评价 1 开发者遴选
     */
    private Long bizType;
    /**
     * 节点级别
     */
    private Long nodeLevel;
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 父节点
     */
    private Long nodeParent;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;

}
