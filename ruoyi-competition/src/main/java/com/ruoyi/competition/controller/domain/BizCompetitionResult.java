package com.ruoyi.competition.controller.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 赛事公布结果对象 biz_competition_result
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_result")
public class BizCompetitionResult extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 团队ID
     */
    private Long bizId;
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
     * 模型ID
     */
    private Long modelId;
    /**
     * 最高得分
     */
    private Double topScore;
    /**
     * 排名
     */
    private Long rankNum;
    /**
     * 赛事ID
     */
    private Long competitionId;
    /**
     * 团队名称
     */
    private String bizName;
    /**
     * 业务类型
     */
    private Long bizType;

}
