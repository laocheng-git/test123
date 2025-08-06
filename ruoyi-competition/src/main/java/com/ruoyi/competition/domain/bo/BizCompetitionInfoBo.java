package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.competition.domain.vo.DataOssVO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 赛事信息业务对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionInfoBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 赛事名称
     */
    @NotBlank(message = "赛事名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionName;

    /**
     * 赛事类型ID
     */
    @NotNull(message = "赛事类型ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long typeId;

    /**
     * 赛事类型名称
     */
//    @NotBlank(message = "赛事类型名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String typeName;

    /**
     * 队伍人数单位
     */
    @NotBlank(message = "队伍人数单位不能为空", groups = { AddGroup.class, EditGroup.class })
    private String teamUnit;

    /**
     * 队伍人数
     */
    @NotNull(message = "队伍人数不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long teamNum;

    /**
     * 发布范围ID
     */
    @NotNull(message = "发布范围ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long publishScopeId;

    /**
     * 发布范围
     */
//    @NotBlank(message = "发布范围不能为空", groups = { AddGroup.class, EditGroup.class })
    private String publishScopeName;

    /**
     * 赛事概要
     */
    @NotBlank(message = "赛事概要不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionSummary;

    /**
     * 赛事规则
     */
    @NotBlank(message = "赛事规则不能为空", groups = { AddGroup.class, EditGroup.class })
    private String rules;

    /**
     * 赛事介绍
     */
    @NotBlank(message = "赛事介绍不能为空", groups = { AddGroup.class, EditGroup.class })
    private String eventIntroduction;

    /**
     * 评分标准
     */
    @NotBlank(message = "评分标准不能为空", groups = { AddGroup.class, EditGroup.class })
    private String scoringCriteria;

    /**
     * 报名开始时间
     */
    @NotNull(message = "报名开始时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date registrationStartTime;

    /**
     * 报名结束时间
     */
    @NotNull(message = "报名结束时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date registrationEndTime;

    /**
     * 作品提交开始时间
     */
    @NotNull(message = "作品提交开始时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitStartTime;

    /**
     * 作品提交结束时间
     */
    @NotNull(message = "作品提交结束时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitEndTime;

    /**
     * 结果公示开始时间
     */
    @NotNull(message = "结果公示开始时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date publishResultStartTime;

    /**
     * 结果公示结束时间
     */
    @NotNull(message = "结果公示结束时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date publishResultEndTime;

    /**
     * 赛事封面
     */
    @NotBlank(message = "赛事封面不能为空", groups = { AddGroup.class, EditGroup.class })
    private String coverOssUrl;

    /**
     * 赛事资料
     */
    @NotBlank(message = "赛事资料不能为空", groups = { AddGroup.class, EditGroup.class })
    private String dataOssUrl;



    /**
     * 是否提交源码 0不提交 1需要提交
     */
    @NotNull(message = "是否提交源码 0不提交 1需要提交不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long submitSourceCode;

    /**
     * 源码提交说明
     */
//    @NotBlank(message = "源码提交说明不能为空", groups = { AddGroup.class, EditGroup.class })
    private String sourceCodeSubmissionInstructions;

    /**
     * 是否提交参赛信息 0不提交 1需要提交
     */
    @NotNull(message = "是否提交参赛信息 0不提交 1需要提交不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long submitCompetitionInformation;

    /**
     * 参赛信息提交说明
     */
//    @NotBlank(message = "参赛信息提交说明不能为空", groups = { AddGroup.class, EditGroup.class })
    private String submitCompetitionInformationInstructions;

    /**
     * 状态
     */
//    @NotNull(message = "状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long status;

    /**
     * 审核状态
     */
//    @NotNull(message = "审核状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long approvalStatus;

    /**
     * 申请人ID
     */
//    @NotNull(message = "申请人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long applyUserId;

    /**
     * 赛事模式ID
     */
    @NotNull(message = "赛事模式ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long modelTypeId;

    /**
     * 赛事模式名称
     */
//    @NotBlank(message = "赛事模式名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelTypeName;

    /**
     * 关联需求ID
     */
    @NotNull(message = "关联需求ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long needId;

    /**
     * 关联需求名称
     */
//    @NotBlank(message = "关联需求名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String needName;

    /**
     * 标准集
     */
    @NotNull(message = "标准集不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long standardOss;
    /**
     * 数据集
     */
    @NotNull(message = "数据集不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long datasetOss;

    /**
     * 资料信息
     */
    private List<DataOssVO> dataOssList;
}
