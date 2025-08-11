package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 需求模板视图对象 nee_template_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */
@Data
@ExcelIgnoreUnannotated
public class NeeTemplateInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 模型名称
     */
    @ExcelProperty(value = "模型名称")
    private String templateName;

    /**
     * 需求类型
     */
    @ExcelProperty(value = "需求类型")
    private String demandType;

    /**
     * 所属领域  H、L、K、HJJ
     */
    @ExcelProperty(value = "所属领域  H、L、K、HJJ")
    private String belongingField;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String remark;


}
