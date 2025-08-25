package com.ruoyi.competition.domain.vo;

import java.util.Date;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 需求数据集视图对象 nee_data_set
 *
 * @author ruoyi
 * @date 2025-08-23
 */
@Data
@ExcelIgnoreUnannotated
public class NeeDataSetVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 需求id
     */
    @ExcelProperty(value = "需求id")
    private Long demandId;

    /**
     * 用户id
     */
    @ExcelProperty(value = "用户id")
    private Long userId;

    /**
     * 文件id
     */
    @ExcelProperty(value = "文件id")
    private Long ossId;

    /**
     * 文件路径
     */
    @ExcelProperty(value = "文件路径")
    private String ossUrl;

    /**
     * 文件名称
     */
    @ExcelProperty(value = "文件名称")
    private String fileName;

    /**
     * 文件类型
     */
    @ExcelProperty(value = "文件类型")
    private String fileType;

    /**
     * 文件版本
     */
    @ExcelProperty(value = "文件版本")
    private Long version;
    /**
     * 上传时间
     */
    @ExcelProperty(value = "上传时间")
    private Date uploadTime;

    /**
     * 文件类型 0数据集  1标准集
     */
    @ExcelProperty(value = "文件类型 0数据集  1标准集")
    private Long fileClass;

    /**
     * 应用标识 1应用  0不应用
     */
    @ExcelProperty(value = "应用标识 1应用  0不应用")
    private Long useFlag;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String remark;


}
