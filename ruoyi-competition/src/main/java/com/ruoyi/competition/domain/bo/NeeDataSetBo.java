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
 * @date 2025-08-23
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
     * 需求id
     */
    @NotNull(message = "需求id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long demandId;

    /**
     * 用户id
     */
    @NotNull(message = "用户id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 文件id
     */
    @NotNull(message = "文件id不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long ossId;

    /**
     * 文件路径
     */
//    @NotBlank(message = "文件路径不能为空", groups = { AddGroup.class, EditGroup.class })
    private String ossUrl;

    /**
     * 文件名称
     */
//    @NotBlank(message = "文件名称不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileName;

    /**
     * 文件类型
     */
//    @NotBlank(message = "文件类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileType;

    /**
     * 版本
     */
//    @NotNull(message = "文件版本不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long version;

    /**
     * 上传时间
     */
//    @NotNull(message = "上传时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date uploadTime;

    /**
     * 文件类型 0数据集  1标准集
     */
    @NotNull(message = "文件类型不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long fileClass;

    /**
     * 应用标识 1应用  0不应用
     */
//    @NotNull(message = "应用标识 1应用  0不应用不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long useFlag;

    /**
     * 描述
     */
//    @NotBlank(message = "描述不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;


}
