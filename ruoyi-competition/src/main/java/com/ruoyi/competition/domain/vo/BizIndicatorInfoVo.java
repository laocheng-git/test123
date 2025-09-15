package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 指标信息视图对象 biz_indicator_info
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@ExcelIgnoreUnannotated
public class BizIndicatorInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 业务类型 0 反馈评价 1 开发者遴选
     */
    @ExcelProperty(value = "业务类型 0 反馈评价 1 开发者遴选")
    private Long bizType;

    /**
     * 节点级别
     */
    @ExcelProperty(value = "节点级别")
    private Long nodeLevel;

    /**
     * 节点名称
     */
    @ExcelProperty(value = "节点名称")
    private String nodeName;

    /**
     * 父节点
     */
    @ExcelProperty(value = "父节点")
    private Long nodeParent;


}
