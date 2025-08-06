package com.ruoyi.competition.domain.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 赛事信息业务对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
public class BizCompetitionInfoImportExcelBo  {

    /**
     * 赛事名称
     */
    @ExcelProperty("赛事名称")
    private String competitionName;

    /**
     * 赛事类型
     */
    @ExcelProperty("赛事类型")
    private String typeName;


    /**
     * 队伍人数单位
     */
    @ExcelProperty("队伍人数单位")
    private String teamUnit;

    /**
     * 队伍人数
     */
    @ExcelProperty("队伍人数")
    private Long teamNum;

    /**
     * 发布范围ID
     */
    @ExcelProperty("发布范围")
    private String publishScopeName;

    /**
     * 赛事概要
     */
    @ExcelProperty("赛事概要")
    private String competitionSummary;

    /**
     * 赛事规则
     */
    @ExcelProperty("赛事规则")
    private String rules;

    /**
     * 赛事介绍
     */
    @ExcelProperty("赛事介绍")
    private String eventIntroduction;

    /**
     * 评分标准
     */
    @ExcelProperty("评分标准")
    private String scoringCriteria;

    /**
     * 报名开始时间
     */
    @ExcelProperty("报名开始时间")
    private Date registrationStartTime;

    /**
     * 报名结束时间
     */
    @ExcelProperty("报名结束时间")
    private Date registrationEndTime;

    /**
     * 作品提交开始时间
     */
    @ExcelProperty("作品提交开始时间")
    private Date submitStartTime;

    /**
     * 作品提交结束时间
     */
    @ExcelProperty("作品提交结束时间")
    private Date submitEndTime;

    /**
     * 结果公示开始时间
     */
    @ExcelProperty("结果公示开始时间")
    private Date publishResultStartTime;

    /**
     * 结果公示结束时间
     */
    @ExcelProperty("结果公示结束时间")
    private Date publishResultEndTime;

    /**
     * 是否提交源码 0不提交 1需要提交
     */
    @ExcelProperty("是否提交源码")
    private String isSubmitSourceCode;

    /**
     * 源码提交说明
     */
    @ExcelProperty("源码提交说明")
    private String sourceCodeSubmissionInstructions;

    /**
     * 是否提交参赛信息 0不提交 1需要提交
     */
    @ExcelProperty("参赛信息提交说明")
    private String isSubmitCompetitionInformation;

    /**
     * 参赛信息提交说明
     */
    @ExcelProperty("参赛信息提交说明")
    private String submitCompetitionInformationInstructions;

    /**
     * 赛事模式名称
     */
    @ExcelProperty("赛事模式")
    private String modelTypeName;

    /**
     * 关联需求名称
     */
    @ExcelProperty("关联需求")
    private String needName;

}
