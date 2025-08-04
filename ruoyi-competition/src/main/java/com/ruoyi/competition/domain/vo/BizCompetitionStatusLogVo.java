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
 * 赛事状态追踪视图对象 biz_competition_status_log
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionStatusLogVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 赛事ID
     */
    @ExcelProperty(value = "赛事ID")
    private Long competitionId;

    /**
     * 状态ID
     */
    @ExcelProperty(value = "状态ID")
    private Long statusId;

    /**
     * 状态名称
     */
    @ExcelProperty(value = "状态名称")
    private String statusName;

    /**
     * 操作人ID
     */
    @ExcelProperty(value = "操作人ID")
    private Long operateUserId;

    /**
     * 操作人名称
     */
    @ExcelProperty(value = "操作人名称")
    private String operateUserName;

    /**
     * 操作时间
     */
    @ExcelProperty(value = "操作时间")
    private Date operateTime;

    /**
     * 审核结果
     */
    @ExcelProperty(value = "审核结果")
    private String auditResult;

    /**
     * 审核意见
     */
    @ExcelProperty(value = "审核意见")
    private String auditOpinion;

    /**
     * 业务时间
     */
    @ExcelProperty(value = "业务时间")
    private Date businessTime;
}
