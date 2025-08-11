package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 需求数据集视图对象 nee_data_set
 *
 * @author ruoyi
 * @date 2025-08-11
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
     * 赛事id
     */
    @ExcelProperty(value = "赛事id")
    private Long competitionId;

    /**
     * 赛事类型
     */
    @ExcelProperty(value = "赛事类型")
    private String competitionType;

    /**
     * 数据集id
     */
    @ExcelProperty(value = "数据集id")
    private Long dataSetId;

    /**
     * 标准集id
     */
    @ExcelProperty(value = "标准集id")
    private Long standardSetId;

    /**
     * 文件名称
     */
    @ExcelProperty(value = "文件名称")
    private String fileName;

    /**
     * 数据格式
     */
    @ExcelProperty(value = "数据格式")
    private String dataFormat;

    /**
     * 数据集状态
     */
    @ExcelProperty(value = "数据集状态")
    private String dataSetState;

    /**
     * 备注1
     */
    @ExcelProperty(value = "备注1")
    private String remark1;

    /**
     * 备注2
     */
    @ExcelProperty(value = "备注2")
    private String remark2;


}
