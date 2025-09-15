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
 * 参赛队伍申请信息对象 biz_competition_team_apply
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_team_apply")
public class BizCompetitionTeamApply extends BaseEntity {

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
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 申请人ID
     */
    private Long userId;
    /**
     * 状态 0待审核 1通过 2驳回
     */
    private Long status;
    /**
     * 申请时间
     */
    private Date applyTime;

    /**
     * 审核意见
     */
    private String approvalOpinion;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 队伍名称
     */
    private String teamName;

    /**
     * 审核人员ID
     */
    private Long approvalUserId;
}
