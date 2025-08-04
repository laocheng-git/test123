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
 * 模型视图对象 biz_comment_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionModelVo implements Serializable {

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
     * 团队ID
     */
    @ExcelProperty(value = "团队ID")
    private Long teamId;

    /**
     * 模型运行文件
     */
    @ExcelProperty(value = "模型运行文件")
    private String runFileUrl;

    /**
     * 模型源代码文件
     */
    @ExcelProperty(value = "模型源代码文件")
    private String sourceFileUrl;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 比赛类型 0个人 1团队
     */
    @ExcelProperty(value = "比赛类型 0个人 1团队")
    private Long userType;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private Date submitTime;

    /**
     * 比赛成绩
     */
    @ExcelProperty(value = "比赛成绩")
    private Long score;

    /**
     * 模型编码
     */
    private String modelCode;
}
