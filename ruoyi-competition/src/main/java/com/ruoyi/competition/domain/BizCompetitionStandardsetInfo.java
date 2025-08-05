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
 * 赛事标准集维护对象 biz_competition_standardset_info
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_standardset_info")
public class BizCompetitionStandardsetInfo extends BaseEntity {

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
     * 是否删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 版本
     */
    @Version
    private Long version;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 格式
     */
    private String fileType;
    /**
     * 上传时间
     */
    private Date uploadTime;
    /**
     * 备注
     */
    private String remark;
    /**
     * 应用标志
     */
    private Long useFlag;

    /**
     * OOS文件ID
     */
    private Long ossId;
    /**
     * OOS文件URL
     */
    private String ossUrl;

}
