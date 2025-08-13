package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求模型提交记录业务对象 nee_model_submit_record
 *
 * @author ruoyi
 * @date 2025-08-13
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeModelSubmitRecordBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 模型名称
     */
    @NotBlank(message = "模型名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String modelName;

    /**
     * 提交人
     */
    @NotBlank(message = "提交人不能为空", groups = { AddGroup.class, EditGroup.class })
    private String submitter;

    /**
     * 提交时间
     */
    @NotNull(message = "提交时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date submitTime;


}
