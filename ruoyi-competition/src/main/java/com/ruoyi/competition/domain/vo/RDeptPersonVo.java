package com.ruoyi.competition.domain.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * 人员部门关联视图对象 r_dept_person
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@ExcelIgnoreUnannotated
public class RDeptPersonVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @ExcelProperty(value = "ID")
    private Long id;

    /**
     * 人员ID
     */
    @ExcelProperty(value = "人员ID")
    private Long personId;

    /**
     * 部门ID
     */
    @ExcelProperty(value = "部门ID")
    private Long deptId;


}
