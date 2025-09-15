package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * 单位信息视图对象 biz_work_unit
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@ExcelIgnoreUnannotated
public class BizWorkUnitVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 单位名称
     */
    @ExcelProperty(value = "单位名称")
    private String unitName;

    /**
     * 点位
     */
    @ExcelProperty(value = "点位")
    private Long location;


}
