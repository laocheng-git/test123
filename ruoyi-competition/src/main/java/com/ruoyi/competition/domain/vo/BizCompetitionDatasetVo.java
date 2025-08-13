package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 赛事信息视图对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionDatasetVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 赛事名称
     */
    @ExcelProperty(value = "赛事名称")
    private String competitionName;

    /**
     * 赛事类型ID
     */
    @ExcelProperty(value = "赛事类型ID")
    private Long typeId;

    /**
     * 赛事类型名称
     */
    @ExcelProperty(value = "赛事类型名称")
    private String typeName;

    /**
     * 发布范围ID
     */
    @ExcelProperty(value = "发布范围ID")
    private Long publishScopeId;

    /**
     * 发布范围
     */
    @ExcelProperty(value = "发布范围")
    private String publishScopeName;

    /**
     * 赛事概要
     */
    @ExcelProperty(value = "赛事概要")
    private String competitionSummary;



    /**
     * 报名开始时间
     */
    @ExcelProperty(value = "报名开始时间")
    private Date registrationStartTime;

    /**
     * 报名结束时间
     */
    @ExcelProperty(value = "报名结束时间")
    private Date registrationEndTime;

    /**
     * 作品提交开始时间
     */
    @ExcelProperty(value = "作品提交开始时间")
    private Date submitStartTime;

    /**
     * 作品提交结束时间
     */
    @ExcelProperty(value = "作品提交结束时间")
    private Date submitEndTime;

    /**
     * 结果公示开始时间
     */
    @ExcelProperty(value = "结果公示开始时间")
    private Date publishResultStartTime;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private Long status;

    /**
     * 赛事模式ID
     */
    @ExcelProperty(value = "赛事模式ID")
    private Long modelTypeId;

    /**
     * 赛事模式名称
     */
    @ExcelProperty(value = "赛事模式名称")
    private String modelTypeName;

    /**
     * 数据集版本
     */
    @ExcelProperty(value = "数据集版本")
    private String datasetVersion;

    /**
     * 标准集版本
     */
    @ExcelProperty(value = "标准集版本")
    private String standardVersion;

    /**
     * 赛事创建时间
     */
    private Date createTime;
}
