package com.ruoyi.competition.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 需求状态追踪视图对象 nee_state_tracing
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@ExcelIgnoreUnannotated
public class NeeStateTracingVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 需求id
     */
    @ExcelProperty(value = "需求id")
    private Long demandId;

    /**
     * 用户id
     */
    @ExcelProperty(value = "用户id")
    private Long userId;

    /**
     * 需求状态
     */
    @ExcelProperty(value = "需求状态")
    private String demandState;

    /**
     * 操作意见
     */
    @ExcelProperty(value = "操作意见")
    private String operationalOpinion;

    /**
     * 操作人
     */
    @ExcelProperty(value = "操作人")
    private String operationalBy;

    /**
     * 操作时间
     */
    @ExcelProperty(value = "操作时间")
    private Date operationalDatetime;


}
