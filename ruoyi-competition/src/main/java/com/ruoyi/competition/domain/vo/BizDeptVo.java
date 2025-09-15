package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 部门信息视图对象 biz_dept
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@ExcelIgnoreUnannotated
public class BizDeptVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 单位ID
     */
    @ExcelProperty(value = "单位ID")
    private Long unitId;

    /**
     * 部门名称
     */
    @ExcelProperty(value = "部门名称")
    private String deptName;

    /**
     * 单位名称
     */
    @ExcelProperty(value = "单位名称")
    private String unitName;


}
