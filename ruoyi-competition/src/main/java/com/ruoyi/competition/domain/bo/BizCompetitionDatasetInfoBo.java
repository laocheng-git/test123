package com.ruoyi.competition.domain.bo;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.validate.AddGroup;
import com.ruoyi.common.core.validate.EditGroup;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 赛事数据集维护业务对象 biz_competition_dataset_info
 *
 * @author ruoyi
 * @date 2025-08-04
 */
@Accessors(chain = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class BizCompetitionDatasetInfoBo extends BaseEntity {

    /**
     * ID
     */
    @NotNull(message = "ID不能为空", groups = { EditGroup.class })
    private Long id;

    /**
     * 赛事ID
     */
    @NotNull(message = "赛事ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long competitionId;

    /**
     * 用户ID
     */
//    @NotNull(message = "用户ID不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long userId;

    /**
     * 文件名
     */
//    @NotBlank(message = "文件名不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileName;

    /**
     * 格式
     */
//    @NotBlank(message = "格式不能为空", groups = { AddGroup.class, EditGroup.class })
    private String fileType;

    /**
     * 上传时间
     */
//    @NotNull(message = "上传时间不能为空", groups = { AddGroup.class, EditGroup.class })
    private Date uploadTime;

    /**
     * 备注
     */
//    @NotBlank(message = "备注不能为空", groups = { AddGroup.class, EditGroup.class })
    private String remark;

    /**
     * 应用标志
     */
//    @NotNull(message = "应用标志不能为空", groups = { AddGroup.class, EditGroup.class })
    private Long useFlag;

    /**
     * OOS文件ID
     */
    @NotNull(message = "文件ID不能为空")
    private Long ossId;
    /**
     * OOS文件URL
     */
    private String ossUrl;

    /**
     * 类型 0 数据集 1标准集
     */
    @NotNull(message = "类型不能为空  0 数据集 1标准集")
    private Long dataType;
}
