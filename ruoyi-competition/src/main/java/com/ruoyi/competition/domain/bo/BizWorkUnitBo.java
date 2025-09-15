package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 单位信息业务对象 biz_work_unit
 *
 * @author ruoyi
 * @date 2025-09-15
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class BizWorkUnitBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 单位名称
     */
    @NotBlank(message = "单位名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String unitName;

    /**
     * 点位
     */
    @NotNull(message = "点位不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long location;


}
