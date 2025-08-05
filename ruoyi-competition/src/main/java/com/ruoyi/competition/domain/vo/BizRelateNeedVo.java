package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 赛事关联需求视图对象 biz_relate_need
 *
 * @author ruoyi
 * @date 2025-08-05
 */
@Data
@ExcelIgnoreUnannotated
public class BizRelateNeedVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 需求名称
     */
    @ExcelProperty(value = "需求名称")
    private String name;

    /**
     * 所属领域
     */
    @ExcelProperty(value = "所属领域")
    private String belongField;

    /**
     * 技术分类
     */
    @ExcelProperty(value = "技术分类")
    private String technicalClass;

    /**
     * 关键词
     */
    @ExcelProperty(value = "关键词")
    private String keyWords;

    /**
     * 思维导图
     */
    @ExcelProperty(value = "思维导图")
    private String mindFileUrl;

    /**
     * 需求文件
     */
    @ExcelProperty(value = "需求文件")
    private String files;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 需求描述
     */
    @ExcelProperty(value = "需求描述")
    private String needDesc;


}
