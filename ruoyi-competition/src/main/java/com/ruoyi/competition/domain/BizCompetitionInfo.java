package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 赛事信息对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_info")
public class BizCompetitionInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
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
     * 队伍人数
     */
    private Long teamNum;
    /**
     * 发布范围ID
     */
    private Long publishScopeId;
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
     * 关联需求ID
     */
    private Long needId;
    /**
     * 需求名称
     */
    private String needName;


    /**
     * 收藏数量
     */
    private Long collectNum;

    /**
     * 浏览数量
     */
    private Long viewNum;

    private String dataOssName;
    private Long dataOssId;

    /**
     * 点赞人数
     */
    private Long likeNum;
    /**
     * 评论人数
     */
    private Long commentNum;
    /**
     * 报名团队数
     */
    private Long applyTeamNum;
    /**
     * 报名团队成员数量
     */
    private Long applyTeamUserNum;
    /**
     * 数据集版本
     */
    private Long datasetOssVersion;
    /**
     * 标准集版本
     */
    private Long standardOssVersion;
    /**
     * 审核人员ID
     */
    private Long approvalUserId;
    /**
     * 审核人员姓名
     */
    private String approvalUserName;
    /**
     * 审核时间
     */
    private Date approvalTime;
    /**
     * 审核结论（状态名称）
     */
    private String approvalResult;
    /**
     * 审核意见
     */
    private String approvalOpinion;

    /**
     * 需求信息JSON
     */
    private String needJson;
    /**
     * 报名通过团队人数
     */
    private Long applyPassTeamNum;
    /**
     * 报名通过人员数量
     */
    private Long applyPassMemberNum;
    /**
     * 报名通过人员头像 展示5个
     */
    private String applyPassMemberAvatar;

    /**
     * 算法
     */
    private String algorithmMethod;

    /**
     * 开发语言
     */
    private String devLanguage;

}
