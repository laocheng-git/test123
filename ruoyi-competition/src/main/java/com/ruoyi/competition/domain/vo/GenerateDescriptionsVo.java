package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import lombok.Data;

import java.io.Serializable;

/**
 *根据关键字生成需求描述
 * @author czz
 */
@Data
@ExcelIgnoreUnannotated
public class GenerateDescriptionsVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关键词
     */
    private String keyWords;

    /**
     * 需求类型
     */
    private String demandType;

    /**
     * 所属领域
     */
    private String belongingField;

    /**
     * 任务场景
     */
    private String taskScene;

    /**
     * 任务方向
     */
    private String taskDirection;




}
