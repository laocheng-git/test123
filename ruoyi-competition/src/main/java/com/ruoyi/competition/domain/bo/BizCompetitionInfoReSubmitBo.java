package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.competition.domain.vo.DataOssVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 赛事信息业务对象 biz_competition_info
 *
 * @author ruoyi
 * @date 2025-07-31
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionInfoReSubmitBo extends BaseEntity {

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事Id不能为空")
    private Long competitionId;

    /**
     * 赛事名称
     */
    @NotBlank(message = "赛事名称不能为空")
    private String competitionName;

    /**
     * 赛事类型ID
     */
    @NotNull(message = "赛事类型ID不能为空")
    private Long typeId;

    /**
     * 队伍人数单位
     */
    @NotBlank(message = "队伍人数单位不能为空")
    private String teamUnit;

    /**
     * 队伍人数
     */
    @NotNull(message = "队伍人数不能为空")
    private Long teamNum;

    /**
     * 发布范围ID
     */
    @NotNull(message = "发布范围ID不能为空")
    private Long publishScopeId;


    /**
     * 赛事概要
     */
    @NotBlank(message = "赛事概要不能为空")
    private String competitionSummary;

    /**
     * 赛事规则
     */
    @NotBlank(message = "赛事规则不能为空")
    private String rules;

    /**
     * 赛事介绍
     */
    @NotBlank(message = "赛事介绍不能为空")
    private String eventIntroduction;

    /**
     * 评分标准
     */
    @NotBlank(message = "评分标准不能为空")
    private String scoringCriteria;

    /**
     * 报名开始时间
     */
    @NotNull(message = "报名开始时间不能为空")
    private Date registrationStartTime;

    /**
     * 报名结束时间
     */
    @NotNull(message = "报名结束时间不能为空")
    private Date registrationEndTime;

    /**
     * 作品提交开始时间
     */
    @NotNull(message = "作品提交开始时间不能为空")
    private Date submitStartTime;

    /**
     * 作品提交结束时间
     */
    @NotNull(message = "作品提交结束时间不能为空")
    private Date submitEndTime;

    /**
     * 结果公示开始时间
     */
    @NotNull(message = "结果公示开始时间不能为空")
    private Date publishResultStartTime;

    /**
     * 结果公示结束时间
     */
    @NotNull(message = "结果公示结束时间不能为空")
    private Date publishResultEndTime;

    /**
     * 赛事封面
     */
    @NotBlank(message = "赛事封面不能为空")
    private String coverOssUrl;

    /**
     * 赛事资料
     */
    @NotBlank(message = "赛事资料不能为空")
    private String dataOssUrl;
    @NotNull(message = "赛事资料ID不能为空")
    private Long dataOssId;
    @NotBlank(message = "赛事资料名称不能为空")
    private String dataOssName;


    /**
     * 是否提交源码 0不提交 1需要提交
     */
    @NotNull(message = "是否提交源码 0不提交 1需要提交不能为空")
    private Long submitSourceCode;

    /**
     * 源码提交说明
     */
    private String sourceCodeSubmissionInstructions;

    /**
     * 是否提交参赛信息 0不提交 1需要提交
     */
    @NotNull(message = "是否提交参赛信息 0不提交 1需要提交不能为空")
    private Long submitCompetitionInformation;

    /**
     * 参赛信息提交说明
     */
    private String submitCompetitionInformationInstructions;


    /**
     * 赛事模式ID
     */
    @NotNull(message = "赛事模式ID不能为空")
    private Long modelTypeId;

    /**
     * 关联需求ID
     */
    @NotNull(message = "关联需求ID不能为空")
    private Long needId;

    /**
     * 标准集
     */
    @NotNull(message = "标准集不能为空")
    private Long standardOss;
    /**
     * 数据集
     */
    @NotNull(message = "数据集不能为空")
    private Long datasetOss;

    /**
     * 资料信息
     */
    private List<DataOssVO> dataOssList;
}
