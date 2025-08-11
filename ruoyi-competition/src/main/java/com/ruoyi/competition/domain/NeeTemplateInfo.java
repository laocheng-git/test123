package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求模板对象 nee_template_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_template_info")
public class NeeTemplateInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 模型名称
     */
    private String templateName;
    /**
     * 需求类型
     */
    private String demandType;
    /**
     * 所属领域  H、L、K、HJJ
     */
    private String belongingField;
    /**
     * 描述
     */
    private String remark;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
