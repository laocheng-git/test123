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
 * 赛事状态追踪对象 biz_competition_status_log
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_status_log")
public class BizCompetitionStatusLog extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 赛事ID
     */
    private Long competitionId;
    /**
     * 状态ID
     */
    private Long statusId;
    /**
     * 状态名称
     */
    private String statusName;
    /**
     * 操作人ID
     */
    private Long operateUserId;
    /**
     * 操作人名称
     */
    private String operateUserName;
    /**
     * 操作时间
     */
    private Date operateTime;

    /**
     * 业务时间
     */
    private Date businessTime;
    /**
     * 审核结果
     */
    private String auditResult;
    /**
     * 审核意见
     */
    private String auditOpinion;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;

}
