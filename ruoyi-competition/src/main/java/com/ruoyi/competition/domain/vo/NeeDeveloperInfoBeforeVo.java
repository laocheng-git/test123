package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 需求开发者信息(前)视图对象 nee_developer_info_before
 *
 * @author ruoyi
 * @date 2025-09-03
 */
@Data
@ExcelIgnoreUnannotated
public class NeeDeveloperInfoBeforeVo implements Serializable {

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
    private Double abilityEvaluation;

    /**
     * 联系方式
     */
    @ExcelProperty(value = "联系方式")
    private String contactInformation;

    /**
     * 性别
     */
    @ExcelProperty(value = "性别")
    private String developSex;

    /**
     * 技能专长
     */
    @ExcelProperty(value = "技能专长")
    private String skillExpertise;

    /**
     * 领域专长
     */
    @ExcelProperty(value = "领域专长")
    private String domainExpertise;

    /**
     * 开发者id
     */
    @ExcelProperty(value = "开发者id")
    private Long developId;

    /**
     * 需求id
     */
    @ExcelProperty(value = "需求id")
    private Long demandId;

    /**
     * 出生日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date birthDate;

    private Long sex;

    private String nickName;
}
