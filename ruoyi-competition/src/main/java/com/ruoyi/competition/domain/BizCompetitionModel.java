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
 * 模型对象 biz_comment_model
 *
 * @author ruoyi
 * @date 2025-08-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_comment_model")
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
    private Long score;
    /**
     * 模型编码
     */
    private String modelCode;

}
