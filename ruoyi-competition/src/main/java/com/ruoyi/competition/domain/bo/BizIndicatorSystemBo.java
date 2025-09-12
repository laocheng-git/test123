package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 指标体系业务对象 biz_indicator_system
 *
 * @author ruoyi
 * @date 2025-08-26
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizIndicatorSystemBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 体系名称
     */
    @NotBlank(message = "体系名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String name;

    /**
     * 模型领域
     */
    @NotBlank(message = "模型领域不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelField;

    /**
     * 备注
     */
//    @NotBlank(message = "备注不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;

    /**
     * 求和方法
     */
    @NotNull(message = "求和方法不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long sumMethod;

    /**
     * 状态 0未使用 1使用中
     */
//    @NotNull(message = "状态 0未使用 1使用中不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long status;

    /**
     * 操作人ID
     */
//    @NotNull(message = "操作人ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long operatorId;

    /**
     * 指标体系
     */
    private BizIndicatorSystemItemAddBo systemItemAddBo;

    /**
     * 指标体系业务类型
     */
    @NotNull(message = "指标体系业务类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long bizType;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
