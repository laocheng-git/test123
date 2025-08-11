package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.validation.constraints.*;

import java.util.Date;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 需求文件业务对象 nee_file_info
 *
 * @author ruoyi
 * @date 2025-08-11
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NeeFileInfoBo extends BaseEntity {

    /**
     * 主键
     */
    @NotNull(message = "主键不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 需求id
     */
    @NotNull(message = "需求id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long demandId;

    /**
     * 文件类型
     */
    @NotBlank(message = "文件类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileType;

    /**
     * 文件名称
     */
    @NotBlank(message = "文件名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileName;

    /**
     * 文件路径
     */
    @NotBlank(message = "文件路径不能为空", groups = { AddGroup.class, EditGroup.class })
    private String filePath;

    /**
     * 文件后缀
     */
    @NotBlank(message = "文件后缀不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileSuffix;

    /**
     * 描述
     */
    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;

    /**
     * 修改人
     */
    @NotBlank(message = "修改人不能为空", groups = { AddGroup.class, EditGroup.class })
    private String updateBu;


}
