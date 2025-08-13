package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 需求开发者信息视图对象 nee_demand_developer_info
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@Data
@ExcelIgnoreUnannotated
public class NeeDemandDeveloperInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 姓名
     */
    @ExcelProperty(value = "姓名")
    private String developName;

    /**
     * 单位
     */
    @ExcelProperty(value = "单位")
    private String developUnit;

    /**
     * 部门
     */
    @ExcelProperty(value = "部门")
    private String developDepartment;

    /**
     * 能力评分
     */
    @ExcelProperty(value = "能力评分")
    private String abilityEvaluation;

    /**
     * 联系方式
     */
    @ExcelProperty(value = "联系方式")
    private String contactInformation;


}
