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
 * 赛事团队结果视图对象 biz_competition_team_result
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionTeamResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 团队ID
     */
    @ExcelProperty(value = "团队ID")
    private String teamId;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private Date submitTime;

    /**
     * 模型编码
     */
    @ExcelProperty(value = "模型编码")
    private String modelCode;

    /**
     * 最高得分
     */
    @ExcelProperty(value = "最高得分")
    private Long topScore;


}
