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
 * 赛事个人结果对象 biz_competition_person_result
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_person_result")
public class BizCompetitionPersonResult extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 参赛人ID
     */
    private Long userId;
    /**
     * 申请时间
     */
    private Date applyTime;
    /**
     * 审核状态
     */
    private Long applyStatus;
    /**
     * 申请人ID
     */
    private Long applyUserId;
    /**
     * 模型编码
     */
    private String modelCode;
    /**
     * 提交时间
     */
    private Date submitTime;
    /**
     * 最高得分
     */
    private Long topScore;

}
