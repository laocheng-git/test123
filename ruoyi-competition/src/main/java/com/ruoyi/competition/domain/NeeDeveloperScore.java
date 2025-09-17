package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 开发者遴选计算分数对象 nee_developer_score
 *
 * @author ruoyi
 * @date 2025-09-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_developer_score")
public class NeeDeveloperScore extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 开发人员ID
     */
    private Long userId;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;
    /**
     * 2级分数
     */
    private String level2ScoreJson;
    /**
     * 2_3级分数
     */
    private String level3ScoreJson;
    /**
     * 系统ID
     */
    private Long systemId;
    /**
     * 业务类型
     */
    private Long bizType;
    /**
     * 分数
     */
    private Double score;

}
