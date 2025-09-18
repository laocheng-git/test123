package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.annotation.ExcelDictFormat;
import com.ruoyi.common.convert.ExcelDictConvert;
import lombok.Data;
import java.util.Date;

import java.io.Serializable;

/**
 * 模型评分视图对象 biz_model_score
 *
 * @author ruoyi
 * @date 2025-09-17
 */
@Data
@ExcelIgnoreUnannotated
public class BizModelScoreVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ExcelProperty(value = "主键")
    private Long id;

    /**
     * 模型ID
     */
    @ExcelProperty(value = "模型ID")
    private Long modelId;

    /**
     * 模型分数
     */
    @ExcelProperty(value = "模型分数")
    private Double systemScore;;

    /**
     * 校验分数
     */
    @ExcelProperty(value = "校验分数")
    private Double checkScore;

    /**
     * 2级节点数据
     */
    @ExcelProperty(value = "2级节点数据")
    private String node2Json;

    /**
     * 3级节点数据
     */
    @ExcelProperty(value = "3级节点数据")
    private String node3Json;

    /**
     * 系统ID
     */
    @ExcelProperty(value = "系统ID")
    private Long systemId;

    /**
     * 业务类型
     */
    @ExcelProperty(value = "业务类型")
    private Long bizType;

    /**
     * 模型名称
     */
    private String modelName;

}
