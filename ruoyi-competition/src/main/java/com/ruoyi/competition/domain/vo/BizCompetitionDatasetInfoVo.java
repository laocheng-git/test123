package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 赛事数据集维护视图对象 biz_competition_dataset_info
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Data
@ExcelIgnoreUnannotated
public class BizCompetitionDatasetInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 业务ID
     */
    @ExcelProperty(value = "业务ID")
    private Long bizId;

    /**
     * 用户ID
     */
    @ExcelProperty(value = "用户ID")
    private Long userId;

    /**
     * 文件名
     */
    @ExcelProperty(value = "文件名")
    private String fileName;

    /**
     * 格式
     */
    @ExcelProperty(value = "格式")
    private String fileType;

    /**
     * 上传时间
     */
    @ExcelProperty(value = "上传时间")
    private Date uploadTime;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 应用标志
     */
    @ExcelProperty(value = "应用标志")
    private Long useFlag;

    /**
     * 文件ID
     */
    @ExcelProperty(value = "文件ID")
    private Long ossId;

    /**
     * 文件URL
     */
    @ExcelProperty(value = "文件URL")
    private String ossUrl;

    /**
     * 类型 0 数据集 1标准集
     */
    @ExcelProperty(value = "类型 0 数据集 1标准集")
    private Long dataType;

    /**
     * 业务类型 0赛事 1需求
     */
    @ExcelProperty(value = "业务类型 0赛事 1需求")
    private Long bizType;

    /**
     * 版本
     */
    private Long version;
}
