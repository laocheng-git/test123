package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 指标体系明细业务对象 biz_indicator_system_item
 *
 * @author ruoyi
 * @date 2025-08-26
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizIndicatorSystemItemBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 体系ID
     */
    @NotNull(message = "体系ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long systemId;

    /**
     * 节点名称
     */
    @NotBlank(message = "节点名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String nodeName;

    /**
     * 节点级别
     */
    @NotNull(message = "节点级别不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long nodeLevel;

    /**
     * 父节点ID
     */
    @NotNull(message = "父节点ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long nodeParent;

    /**
     * 备注
     */
    @NotBlank(message = "备注不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;

    /**
     * 指标权重
     */
    @NotNull(message = "指标权重不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long indicatorWeight;

    /**
     * 计算方法
     */
//    @NotNull(message = "计算方法不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long calcMethod;

    /**
     * 操作人ID
     */
    @NotNull(message = "操作人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long operatorId;

    /**
     * 指标分类
     */
    private Long indicatorClass;


    private Long bizType;

    /**
     * 版本
     */
    private Long systemVersion;
}
