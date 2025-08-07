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
 * 赛事团队结果对象 biz_competition_team_result
 *
 * @author ruoyi
 * @date 2025-07-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_team_result")
public class BizCompetitionTeamResult extends BaseEntity {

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
     * 提交时间
     */
    private Date submitTime;
    /**
     * 模型编码
     */
    private Long modelId;
    /**
     * 最高得分
     */
    private Double topScore;

    /**
     * 赛事ID
     */
    private Long competitionId;

    /**
     * 团队名称
     */
    private String teamName;

    /**
     * 排名
     */
    private Long rankNum;

}
