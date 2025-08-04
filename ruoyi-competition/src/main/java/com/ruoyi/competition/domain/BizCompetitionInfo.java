package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 赛事信息对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_info")
public class BizCompetitionInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 赛事名称
     */
    private String competitionName;
    /**
     * 赛事类型ID
     */
    private Long typeId;
    /**
     * 赛事类型名称
     */
    private String typeName;
    /**
     * 队伍人数单位
     */
    private String teamUnit;
    /**
     * 队伍人数
     */
    private Long teamNum;
    /**
     * 发布范围ID
     */
    private Long publishScopeId;
    /**
     * 发布范围
     */
    private String publishScopeName;
    /**
     * 赛事概要
     */
    private String competitionSummary;
    /**
     * 赛事规则
     */
    private String rules;
    /**
     * 赛事介绍
     */
    private String eventIntroduction;
    /**
     * 评分标准
     */
    private String scoringCriteria;
    /**
     * 报名开始时间
     */
    private Date registrationStartTime;
    /**
     * 报名结束时间
     */
    private Date registrationEndTime;
    /**
     * 作品提交开始时间
     */
    private Date submitStartTime;
    /**
     * 作品提交结束时间
     */
    private Date submitEndTime;
    /**
     * 结果公示开始时间
     */
    private Date publishResultStartTime;
    /**
     * 结果公示结束时间
     */
    private Date publishResultEndTime;
    /**
     * 赛事封面
     */
    private String coverOssUrl;
    /**
     * 赛事资料
     */
    private String dataOssUrl;
    /**
     * 数据集
     */
    private String datasetOssUrl;
    /**
     * 是否提交源码 0不提交 1需要提交
     */
    private Long submitSourceCode;
    /**
     * 源码提交说明
     */
    private String sourceCodeSubmissionInstructions;
    /**
     * 是否提交参赛信息 0不提交 1需要提交
     */
    private Long submitCompetitionInformation;
    /**
     * 参赛信息提交说明
     */
    private String submitCompetitionInformationInstructions;
    /**
     * 删除标记
     */
    @TableLogic
    private Long delFlag;
    /**
     * 状态
     */
    private Long status;
    /**
     * 审核状态
     */
    private Long approvalStatus;
    /**
     * 申请人ID
     */
    private Long applyUserId;
    /**
     * 赛事模式ID
     */
    private Long modelTypeId;
    /**
     * 赛事模式名称
     */
    private String modelTypeName;
    /**
     * 关联需求ID
     */
    private Long needId;
    /**
     * 关联需求名称
     */
    private String needName;
    /**
     * 标准集
     */
    private String standardOssUrl;

    /**
     * 收藏数量
     */
    private Long collectNum;

}
