package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 模型对象 biz_competition_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_model")
public class BizCompetitionModel extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 赛事ID
     */
    private Long competitionId;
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
     * 模型运行文件
     */
    private String runFileUrl;
    /**
     * 模型源代码文件
     */
    private String sourceFileUrl;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 比赛类型 0个人 1团队
     */
    private Long userType;
    /**
     * 提交时间
     */
    private Date submitTime;
    /**
     * 比赛成绩
     */
    private Double score;
    /**
     * 模型编码
     */
    private String modelCode;
    /**
     * 个人名称
     */
    private String userName;
    /**
     * 团队名称
     */
    private String teamName;

}
