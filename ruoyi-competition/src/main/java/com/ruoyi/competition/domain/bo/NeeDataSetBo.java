package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求数据集业务对象 nee_data_set
 *
 * @author ruoyi
 * @date 2025-08-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeDataSetBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 赛事id
     */
    @NotNull(message = "赛事id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 赛事类型
     */
    @NotBlank(message = "赛事类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String competitionType;

    /**
     * 数据集id
     */
    @NotNull(message = "数据集id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long dataSetId;

    /**
     * 标准集id
     */
    @NotNull(message = "标准集id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long standardSetId;

    /**
     * 文件名称
     */
    @NotBlank(message = "文件名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileName;

    /**
     * 数据格式
     */
    @NotBlank(message = "数据格式不能为空", groups = { AddGroup.class, EditGroup.class })
    private String dataFormat;

    /**
     * 数据集状态
     */
    @NotBlank(message = "数据集状态不能为空", groups = { AddGroup.class, EditGroup.class })
    private String dataSetState;

    /**
     * 备注1
     */
    @NotBlank(message = "备注1不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark1;

    /**
     * 备注2
     */
    @NotBlank(message = "备注2不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark2;


}
