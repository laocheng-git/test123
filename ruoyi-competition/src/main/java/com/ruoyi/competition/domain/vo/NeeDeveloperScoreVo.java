package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 开发者遴选计算分数视图对象 nee_developer_score
 *
 * @author ruoyi
 * @date 2025-09-16
 */
@Data
@ExcelIgnoreUnannotated
public class NeeDeveloperScoreVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 开发人员ID
     */
    @ExcelProperty(value = "开发人员ID")
    private Long userId;

    /**
     * 2级分数
     */
    @ExcelProperty(value = "2级分数")
    private String level2ScoreJson;

    /**
     * 2_3级分数
     */
    @ExcelProperty(value = "2_3级分数")
    private String level3ScoreJson;

    /**
     * 系统ID
     */
    @ExcelProperty(value = "系统ID")
    private Long systemId;

    /**
     * 业务类型
     */
    @ExcelProperty(value = "业务类型")
    private Long bizType;

    /**
     * 分数
     */
    @ExcelProperty(value = "分数")
    private Double score;


}
