package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 指标体系明细对象 biz_indicator_system_item
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_indicator_system_item")
public class BizIndicatorSystemItem extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 体系ID
     */
    private Long systemId;
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 节点级别
     */
    private Long nodeLevel;
    /**
     * 父节点ID
     */
    private Long nodeParent;
    /**
     * 备注
     */
    private String remark;
    /**
     * 指标权重
     */
    private Double indicatorWeight;
    /**
     * 计算方法
     */
    private Long calcMethod;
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
     * 指标分类
     */
    private Long indicatorClass;


    private Long bizType;

    /**
     * 版本
     */
    private Long systemVersion;
}
