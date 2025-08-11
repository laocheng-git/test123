package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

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
     * 资料
     */
    @ExcelProperty(value = "资料")
    private String informationFileUrl;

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




}
