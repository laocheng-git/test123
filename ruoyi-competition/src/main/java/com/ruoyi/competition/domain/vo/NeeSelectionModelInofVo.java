package com.ruoyi.competition.domain.vo;

import java.util.Date;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 模型遴选数据视图对象 nee_selection_model_inof
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@ExcelIgnoreUnannotated
public class NeeSelectionModelInofVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 模型id
     */
    @ExcelProperty(value = "模型id")
    private Long modelId;

    /**
     * 需求id
     */
    @ExcelProperty(value = "需求id")
    private Long demandId;

    /**
     * 模型名称
     */
    @ExcelProperty(value = "模型名称")
    private String modelName;

    /**
     * 提交单位
     */
    @ExcelProperty(value = "提交单位")
    private String subUnit;

    /**
     * 提交部门
     */
    @ExcelProperty(value = "提交部门")
    private String subDept;

    /**
     * 关键词
     */
    @ExcelProperty(value = "关键词")
    private String keyWords;

    /**
     * 相似度
     */
    @ExcelProperty(value = "相似度")
    private String similarity;

    /**
     * 反馈分数
     */
    @ExcelProperty(value = "反馈分数")
    private Double feedbackScore;

    /**
     * 提交时间
     */
    @ExcelProperty(value = "提交时间")
    private Date subTime;

    /**
     * 技术分类  java\python\c\c++
     */
    @ExcelProperty(value = "技术分类")
    private String techniqueClass;
    /**
     * 所属领域  H、L、K、HJJ
     */
    @ExcelProperty(value = "所属领域")
    private String belongingField;

}
