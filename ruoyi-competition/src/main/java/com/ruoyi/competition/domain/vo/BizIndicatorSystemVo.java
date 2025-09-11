package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 指标体系视图对象 biz_indicator_system
 *
 * @author ruoyi
 * @date 2025-08-26
 */
@Data
@ExcelIgnoreUnannotated
public class BizIndicatorSystemVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 体系名称
     */
    @ExcelProperty(value = "体系名称")
    private String name;

    /**
     * 模型领域
     */
    @ExcelProperty(value = "模型领域")
    private String modelField;

    /**
     * 模型领域 描述
     */
    private String modelFieldDesc;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 求和方法
     */
    @ExcelProperty(value = "求和方法")
    private Long sumMethod;
    private String sumMethodDesc;

    /**
     * 状态 0未使用 1使用中
     */
    @ExcelProperty(value = "状态 0未使用 1使用中")
    private Long status;

    /**
     * 操作人ID
     */
    @ExcelProperty(value = "操作人ID")
    private Long operatorId;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    @ExcelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 指标体系明细
     */
    private BizIndicatorSystemItemVo itemVo;

    /**
     * 版本号
     */
    private Long version;

    private String keywords;

    /**
     * 指标体系业务类型
     */
    private Long bizType;
}
