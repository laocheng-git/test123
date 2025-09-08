package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 模型遴选指标视图对象 mod_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@Data
@ExcelIgnoreUnannotated
public class ModIndicatorInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @ExcelProperty(value = "主键id")
    private Long id;

    /**
     * 指标体系id
     */
    @ExcelProperty(value = "指标体系id")
    private Long indicatorSystemId;

    /**
     * 指标名称
     */
    @ExcelProperty(value = "指标名称")
    private String indicatorName;

    /**
     * 指标权重
     */
    @ExcelProperty(value = "指标权重")
    private Long indicatorWeight;

    /**
     * 计算方法
     */
    @ExcelProperty(value = "计算方法")
    private String calculationMethod;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String remark;


}
