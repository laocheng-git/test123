package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 参赛队伍对象 biz_competition_team
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_team")
public class BizCompetitionTeam extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 团队名称
     */
    private String teamName;
    /**
     * 团队描述
     */
    private String teamDesc;
    /**
     * 是否删除
     */
    @TableLogic
    private Long delFlag;

    private Long leaderUserId;
}
