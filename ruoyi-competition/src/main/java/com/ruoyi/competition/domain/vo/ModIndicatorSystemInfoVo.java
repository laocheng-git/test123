package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import com.ruoyi.competition.domain.bo.ModIndicatorInfoBo;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 模型遴选指标体系视图对象 mod_indicator_system_info
 *
 * @author ruoyi
 * @date 2025-09-08
 */
@Data
@ExcelIgnoreUnannotated
public class ModIndicatorSystemInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @ExcelProperty(value = "主键id")
    private Long id;

    /**
     * 指标体系名称
     */
    @ExcelProperty(value = "指标体系名称")
    private String indicatorSystemName;

    /**
     * 求和方法
     */
    @ExcelProperty(value = "求和方法")
    private String summationMethod;

    /**
     * 描述
     */
    @ExcelProperty(value = "描述")
    private String remark;

    /**
     * 应用状态
     */
    @ExcelProperty(value = "应用状态")
    private Long state;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;


    /**
     * 模型遴选指标数据
     * */
    private List<ModIndicatorInfoVo> modIndicatorInfoVoList;


}
