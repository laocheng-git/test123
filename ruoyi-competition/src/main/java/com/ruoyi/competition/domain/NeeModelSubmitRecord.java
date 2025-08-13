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
 * 需求模型提交记录对象 nee_model_submit_record
 *
 * @author ruoyi
 * @date 2025-08-13
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_model_submit_record")
public class NeeModelSubmitRecord extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 模型名称
     */
    private String modelName;
    /**
     * 提交人
     */
    private String submitter;
    /**
     * 提交时间
     */
    private Date submitTime;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
