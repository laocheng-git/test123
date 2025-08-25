package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 赛事数据集维护对象 biz_competition_dataset_info
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_competition_dataset_info")
public class BizCompetitionDatasetInfo extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 业务ID
     */
    private Long bizId;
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
     * 文件ID
     */
    private Long ossId;
    /**
     * 文件URL
     */
    private String ossUrl;
    /**
     * 类型 0 数据集 1标准集
     */
    private Long dataType;
    /**
     * 业务类型 0赛事 1需求
     */
    private Long bizType;

}
