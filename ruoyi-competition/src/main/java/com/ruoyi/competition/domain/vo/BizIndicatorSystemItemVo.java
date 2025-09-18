package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 指标体系明细视图对象 biz_indicator_system_item
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@ExcelIgnoreUnannotated
public class BizIndicatorSystemItemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 体系ID
     */
    @ExcelProperty(value = "体系ID")
    private Long systemId;

    /**
     * 节点名称
     */
    @ExcelProperty(value = "节点名称")
    private String nodeName;

    /**
     * 节点级别
     */
    @ExcelProperty(value = "节点级别")
    private Long nodeLevel;

    /**
     * 父节点ID
     */
    @ExcelProperty(value = "父节点ID")
    private Long nodeParent;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 指标权重
     */
    @ExcelProperty(value = "指标权重")
    private Double indicatorWeight;

    /**
     * 计算方法
     */
    @ExcelProperty(value = "计算方法")
    private Long calcMethod;

    /**
     * 操作人ID
     */
    @ExcelProperty(value = "操作人ID")
    private Long operatorId;

    /**
     * 指标分类
     */
    private Long indicatorClass;


    private Long bizType;

    /**
     * 子指标体系
     */
    private List<BizIndicatorSystemItemVo> children = new ArrayList<>();

    /**
     * 版本
     */
    private Long systemVersion;
}
