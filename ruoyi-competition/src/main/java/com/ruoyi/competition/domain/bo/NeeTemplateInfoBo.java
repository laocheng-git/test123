package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求模板业务对象 nee_template_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeTemplateInfoBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String templateName;

    /**
     * 需求类型
     */
    @NotBlank(message = "需求类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String demandType;

    /**
     * 所属领域  H、L、K、HJJ
     */
    @NotBlank(message = "所属领域  H、L、K、HJJ不能为空", groups = { AddGroup.class, EditGroup.class })
    private String belongingField;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;


}
