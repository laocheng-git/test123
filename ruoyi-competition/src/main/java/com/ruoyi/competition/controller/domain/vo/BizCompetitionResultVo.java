package com.ruoyi.competition.controller.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 赛事公布结果视图对象 biz_competition_result
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionResultVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 团队ID/人员ID
     */
    @ExcelProperty(value = "团队ID")
    private Long bizId;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private Date submitTime;

    /**
     * 模型ID
     */
    @ExcelProperty(value = "模型ID")
    private Long modelId;

    /**
     * 最高得分
     */
    @ExcelProperty(value = "最高得分")
    private Double topScore;

    /**
     * 排名
     */
    @ExcelProperty(value = "排名")
    private Long rankNum;

    /**
     * 赛事ID
     */
    @ExcelProperty(value = "赛事ID")
    private Long competitionId;

    /**
     * 团队名称
     */
    @ExcelProperty(value = "团队名称")
    private String bizName;

    /**
     * 业务类型
     */
    @ExcelProperty(value = "业务类型")
    private Long bizType;
}
