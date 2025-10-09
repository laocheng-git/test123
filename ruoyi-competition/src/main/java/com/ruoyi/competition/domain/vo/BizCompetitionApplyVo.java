package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.domain.vo.BizSysUserVo;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 参赛报名视图对象 biz_competition_apply
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionApplyVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 业务ID
     */
    @ExcelProperty(value = "业务ID")
    private Long bizId;

    /**
     * 业务类型 0个人 1团队
     */
    @ExcelProperty(value = "业务类型 0个人 1团队")
    private Long bizType;

    /**
     * 申请时间
     */
    @ExcelProperty(value = "申请时间")
    private Date applyTime;

    /**
     * 审核人员ID
     */
    @ExcelProperty(value = "审核人员ID")
    private Long approvalUserId;
    private String approvalUserName;
    /**
     * 审核时间
     */
    private Date approvalTime;
    /**
     * 审核状态
     */
    @ExcelProperty(value = "审核状态")
    private Long approvalStatus;

    /**
     * 审核意见
     */
    @ExcelProperty(value = "审核意见")
    private String approvalOpinion;

    /**
     * 赛事ID
     */
    @ExcelProperty(value = "赛事ID")
    private Long competitionId;

    /**
     * 队长ID
     */
    @ExcelProperty(value = "队长ID")
    private Long leaderId;

    /**
     * 队员USER_ID拼接字符串
     */
    @ExcelProperty(value = "队员USER_ID拼接字符串")
    private String teamMember;

    /**
     * 业务名称
     */
    @ExcelProperty(value = "业务名称")
    private String bizName;

    /**
     * 赛事名称
     */
    @ExcelProperty(value = "赛事名称")
    private String competitionName;

    /**
     * 赛事类型
     */
    @ExcelProperty(value = "赛事类型")
    private Long competitionTypeId;
    /**
     * 赛事名称
     */
    private String competitionTypeName;

    /**
     * 赛事相关基础信息JSON
     */
    @ExcelProperty(value = "赛事相关基础信息JSON")
    private String competitionJson;

    /**
     * 申请人
     */
    private String createBy;

    /**
    * 关联需求
     */
    private String needName;

    /**
     * 模式名称
     */
    private String modelTypeName;
    /**
     * 赛事类型
     */
    private String typeName;
    /**
     * 发布范围名称
     */
    private String publishScopeName;
    /**
     * 报名资料ID
     */
    @ExcelProperty(value = "报名资料ID")
    private Long applyFileId;

    /**
     * 报名资料名称
     */
    @ExcelProperty(value = "报名资料名称")
    private String applyFileName;

    /**
     * 报名资料ossURL
     */
    @ExcelProperty(value = "报名资料ossURL")
    private String applyFileUrl;

    /**
     * 报名成员信息JSON
     */
    @ExcelProperty(value = "报名成员信息JSON")
    private String applyMemberJson;

    /**
     * 报名用户信息
     */
    private BizSysUserVo applyUser;

    /**
     * 报名团队信息
     */
    private BizCompetitionTeamVo applyTeamVo;

    /**
     * 团队成员信息
     */
    private List<BizSysUserVo> teamMemberList;

    /**
     * 赛事创建人员ID
     */
    private Long competitionCreateId;

    /**
     * 申请人员ID
     */
    private Long applyUserId;

    /**
     * 开发语言
     */
    private String devLanguage;

}
