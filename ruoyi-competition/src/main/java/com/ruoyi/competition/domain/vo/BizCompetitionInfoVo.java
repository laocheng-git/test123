package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import com.ruoyi.common.core.domain.vo.SysUserAvatarVo;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 赛事信息视图对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionInfoVo implements Serializable {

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
     * 队伍人数
     */
    @ExcelProperty(value = "队伍人数")
    private Long teamNum;

    /**
     * 发布范围ID
     */
    @ExcelProperty(value = "发布范围ID")
    private Long publishScopeId;

    /**
     * 赛事概要
     */
    @ExcelProperty(value = "赛事概要")
    private String competitionSummary;

    /**
     * 赛事规则
     */
    @ExcelProperty(value = "赛事规则")
    private String rules;

    /**
     * 赛事介绍
     */
    @ExcelProperty(value = "赛事介绍")
    private String eventIntroduction;

    /**
     * 评分标准
     */
    @ExcelProperty(value = "评分标准")
    private String scoringCriteria;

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
     * 结果公示结束时间
     */
    @ExcelProperty(value = "结果公示结束时间")
    private Date publishResultEndTime;

    /**
     * 赛事封面
     */
    @ExcelProperty(value = "赛事封面")
    private String coverOssUrl;

    /**
     * 赛事资料
     */
    @ExcelProperty(value = "赛事资料")
    private String dataOssUrl;

    /**
     * 数据集
     */
    @ExcelProperty(value = "数据集")
    private String datasetOssUrl;
    /**
     * 数据集名称
     */
    private String datasetOssName;
    /**
     * 标准集ID
     */
    private Long datasetOssId;

    /**
     * 是否提交源码 0不提交 1需要提交
     */
    @ExcelProperty(value = "是否提交源码 0不提交 1需要提交")
    private Long submitSourceCode;

    /**
     * 源码提交说明
     */
    @ExcelProperty(value = "源码提交说明")
    private String sourceCodeSubmissionInstructions;

    /**
     * 是否提交参赛信息 0不提交 1需要提交
     */
    @ExcelProperty(value = "是否提交参赛信息 0不提交 1需要提交")
    private Long submitCompetitionInformation;

    /**
     * 参赛信息提交说明
     */
    @ExcelProperty(value = "参赛信息提交说明")
    private String submitCompetitionInformationInstructions;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private Long status;

    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    private Long approvalStatus;

    /**
     * 申请人ID
     */
    @ExcelProperty(value = "申请人ID")
    private Long applyUserId;

    /**
     * 赛事模式ID
     */
    @ExcelProperty(value = "赛事模式ID")
    private Long modelTypeId;

    /**
     * 关联需求ID
     */
    @ExcelProperty(value = "关联需求ID")
    private Long needId;
    private String needName;

    /**
     * 标准集
     */
    @ExcelProperty(value = "标准集")
    private String standardOssUrl;

    /**
     * 标准集名称
     */
    private String standardOssName;
    /**
     * 标准集ID
     */
    private Long standardOssId;


    /**
     * 资料名称
     */
    private String dataOssName;
    /**
     * 资料ID
     */
    private Long dataOssId;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;


    /**
     * 浏览数量
     */
    private Long viewNum;
    /**
     * 收藏人数
     */
    private Long collectNum;

    /**
     * 评论数量
     */
    private Long commentNum;

    /**
     * 创建人
     */
    private String createBy;
    /**
     * 类型名称
     */
    private String typeName;
    /**
     * 发布范围名称
     */
    private String publishScopeName;
    /**
     * 模式名称
     */
    private String modelTypeName;

    /**
     * 受否展示公布结果按钮 0 不展示 1展示
     */
    private Long showPublishResultButton = 0L;

    public Long getShowPublishResultButton()
    {
        if (this.getSubmitEndTime().getTime() < System.currentTimeMillis() && this.getPublishResultStartTime().getTime() > System.currentTimeMillis()) {
            showPublishResultButton  = 1L;
        }
        return showPublishResultButton;
    }

    /**
     * 点赞人数
     */
    private Long likeNum;
    /**
     * 数据集版本
     */
    private Long datasetOssVersion;
    /**
     * 标准集版本
     */
    private Long standardOssVersion;

    /**
     * 是否展示报名按钮
     */
    public Long showApplyButton = 0L;


    /**
     * 审核人员ID
     */
    @ExcelProperty(value = "审核人员ID")
    private Long approvalUserId;

    /**
     * 审核人员姓名
     */
    @ExcelProperty(value = "审核人员姓名")
    private String approvalUserName;

    /**
     * 审核时间
     */
    @ExcelProperty(value = "审核时间")
    private Date approvalTime;

    /**
     * 审核结论（状态名称）
     */
    @ExcelProperty(value = "审核结论", converter = ExcelDictConvert.class)
    @ExcelDictFormat(readConverterExp = "状态名称")
    private String approvalResult;

    /**
     * 审核意见
     */
    @ExcelProperty(value = "审核意见")
    private String approvalOpinion;


    /**
     * 需求信息JSON
     */
    private String needJson;
    /**
     * 需求描述
     */
    private String needDesc;
    /**
     * 报名通过团队人数
     */
    @ExcelProperty(value = "报名通过团队人数")
    private Long applyPassTeamNum;

    /**
     * 报名通过人员数量
     */
    @ExcelProperty(value = "报名通过人员数量")
    private Long applyPassMemberNum;

    /**
     * 报名通过人员头像 展示5个
     */
    @ExcelProperty(value = "报名通过人员头像 展示5个")
    private String applyPassMemberAvatar;

    private List<SysUserAvatarVo> avatarVoList;

    /**
     * 是否收藏
     */
    private Boolean isCollect = false;
    private Long collectId;

    /**
     * 是否展示下载资料按钮 报名成功
     */
    public Boolean showDownDataFileButton = false;

    /**
     * 是否展示下载数据集
     */
    public Boolean showDataSetButton = false;

    /**
     * 是否展示在线开发按钮
     */
    public Boolean showSubmitOnlineButton = false;

    /**
     * 是否展示提交模型按钮 限制队长
     */
    public Boolean showSubmitModelButton = false;

    /**
     * 是否展示模型成绩
     */
    public Boolean showModelScoreButton = false;

    /**
     * 队伍ID
     */
    private Long teamId;

    /**
     * 队伍名称
     */
    private String teamName;

    /**
     * 报名拒绝原因
     */
    private String applyRejectReason;

    /**
     * 报名状态
     */
    private Long applyStatus;
    /**
     * 报名ID
     */
    private Long oldApplyId;


    /**
     * 算法
     */
    private String algorithmMethod;
    private String algorithmMethodName;

    /**
     * 开发语言
     */
    private String devLanguage;
}
