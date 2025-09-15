package com.ruoyi.competition.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 部门信息对象 biz_dept
 *
 * @author ruoyi
 * @date 2025-09-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_dept")
public class BizDept extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 单位ID
     */
    private Long unitId;
    /**
     * 部门名称
     */
    private String deptName;
    /**
     * 删除标志 0未删除 1删除
     */
    @TableLogic
    private Long delFlag;
    /**
     * 单位名称
     */
    private String unitName;

}
