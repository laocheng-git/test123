package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 参赛报名对象 biz_competition_apply
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_apply")
public class BizCompetitionApply extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 团队ID
     */
    private Long teamId;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 用户类型 0个人 1团队
     */
    private Long userType;
    /**
     * 审核人ID
     */
    private Long approvalUserId;
    /**
     * 申请时间
     */
    private Date applyTime;
    /**
     * 审核状态
     */
    private Long approvalStatus;
    /**
     * 审核意见
     */
    private String approvalOpinion;

    /**
     * 参赛资料
     */
    private String informationFileUrl;

    /**
     * 赛事ID
     */
    private Long competitionId;
}
