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
 * 需求数据集对象 nee_data_set
 *
 * @author ruoyi
 * @date 2025-08-23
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
     * 需求id
     */
    private Long demandId;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 文件id
     */
    private Long ossId;
    /**
     * 文件路径
     */
    private String ossUrl;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 文件版本
     */
    @Version
    private Long version;
    /**
     * 上传时间
     */
    private Date uploadTime;
    /**
     * 文件类型 0数据集  1标准集
     */
    private Long fileClass;
    /**
     * 应用标识 1应用  0不应用
     */
    private Long useFlag;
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
