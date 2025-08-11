package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.util.Date;
import java.math.BigDecimal;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求数据集对象 nee_data_set
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("nee_data_set")
public class NeeDataSet extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id")
    private Long id;
    /**
     * 赛事id
     */
    private Long competitionId;
    /**
     * 赛事类型
     */
    private String competitionType;
    /**
     * 数据集id
     */
    private Long dataSetId;
    /**
     * 标准集id
     */
    private Long standardSetId;
    /**
     * 版本号
     */
    @Version
    private String version;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 数据格式
     */
    private String dataFormat;
    /**
     * 数据集状态
     */
    private String dataSetState;
    /**
     * 备注1
     */
    private String remark1;
    /**
     * 备注2
     */
    private String remark2;
    /**
     * 删除标识
     */
    @TableLogic
    private Long delFlag;

}
