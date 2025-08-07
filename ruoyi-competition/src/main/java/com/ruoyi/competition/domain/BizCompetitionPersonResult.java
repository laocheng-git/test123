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
     * 作品模型ID
     */
    private Long modelId;
    /**
     * 提交时间
     */
    private Date submitTime;
    /**
     * 最高得分
     */
    private Double topScore;

    /**
     * 赛事ID
     */
    private Long competitionId;

    /**
     * 用户名称
     */
    private String userName;
    /**
     * 排名
     */
    private Long rankNum;


}
