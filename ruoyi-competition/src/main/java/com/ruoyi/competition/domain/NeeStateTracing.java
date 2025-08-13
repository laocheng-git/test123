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
import lombok.experimental.Accessors;

/**
 * 需求状态追踪对象 nee_state_tracing
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("nee_state_tracing")
public class NeeStateTracing extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 需求id
     */
    private Long demandId;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 需求状态
     */
    private Long demandState;
    /**
     * 操作意见
     */
    private String operationalOpinion;
    /**
     * 操作人
     */
    private String operationalBy;
    /**
     * 操作时间
     */
    private Date operationalDatetime;

}
