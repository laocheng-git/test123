package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 人员部门关联对象 r_dept_person
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("r_dept_person")
public class RDeptPerson extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 人员ID
     */
    private Long personId;
    /**
     * 部门ID
     */
    private Long deptId;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;

}
